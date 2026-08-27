package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.CreateUploadUrlRequest;
import com.example.employee_management.DTO.Request.DailySubmitCreationRequest;
import com.example.employee_management.DTO.Request.DailySubmitSearchRequest;
import com.example.employee_management.DTO.Request.DailySubmitWeekRequest;
import com.example.employee_management.DTO.Request.SubmitAttachmentRequest;
import com.example.employee_management.DTO.Response.DailySubmitResponse;
import com.example.employee_management.DTO.Response.WeeklyTimeSheetResponse;
import com.example.employee_management.Entity.*;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Enum.SubmitStatus;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.DailyMapper;
import com.example.employee_management.Repository.*;
import com.example.employee_management.Service.AuthService;
import com.example.employee_management.Service.DailySubmitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@SuppressWarnings("unused")
public class DailySubmitServiceImpl implements DailySubmitService {
    private static final BigDecimal MAX_HOURS_PER_DAY = new BigDecimal("24.0");

    private final DailySubmitRepository dailySubmitRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final WeeklySubmitRepository weeklySubmitRepository;
    private final UnlockRequestRepository unlockRequestRepository;
    private final SubmitAttachmentRepository submitAttachmentRepository;
    private final DailyMapper dailyMapper;
    private final AuthService authService;
    @Override
    @Transactional
    public DailySubmitResponse createSubmit(DailySubmitCreationRequest request) {
        // validate
        User employee = userRepository.findById(request.getEmployeeId()).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        Task task = taskRepository.findById(request.getTaskId()).orElseThrow(() -> new AppException(ErrorCode.TASK_NOT_FOUND));
        Project project =  projectRepository.findById(request.getProjectId()).orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));
        if(request.getDate().isAfter(LocalDate.now())) {
            throw new AppException(ErrorCode.DATE_INVALID);
        }
        BigDecimal loggedHours = dailySubmitRepository.getHoursWorkedByEmployeeIdAndDate(request.getEmployeeId(), request.getDate());
        loggedHours = (loggedHours != null) ? loggedHours : BigDecimal.ZERO;
        if (loggedHours.add(request.getHoursWorked()).compareTo(MAX_HOURS_PER_DAY) > 0) {
            throw new AppException(ErrorCode.HOURS_EXCEEDED);
        }

        // kiem tra weekly
        LocalDate startDate = request.getDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endDate = request.getDate().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        WeeklySubmit weeklySubmit = weeklySubmitRepository.findByEmployeeIdAndStartDate(request.getEmployeeId(), startDate)
                .orElseGet(() -> {
                    WeeklySubmit newWeek = WeeklySubmit.builder()
                            .employee(employee)
                            .startDate(startDate)
                            .endDate(endDate)
                            .status(SubmitStatus.NEW)
                            .totalHours(BigDecimal.ZERO)
                            .build();
                    return weeklySubmitRepository.save(newWeek);
                });

        // check nghiep vu
        if(LocalDate.now().isAfter(weeklySubmit.getEndDate())) {
            boolean hasValidKey = unlockRequestRepository.hasValidUnlockKey(request.getEmployeeId(), weeklySubmit.getId(), LocalDateTime.now());
            if (!hasValidKey) {
                throw new AppException(ErrorCode.UNLOCK_KEY_NOT_FOUND);
            }
        }
        // create daily submit
        DailySubmit dailySubmit = DailySubmit.builder()
                .employee(employee)
                .task(task)
                .project(project)
                .date(request.getDate())
                .hoursWorked(request.getHoursWorked())
                .workDescription(request.getWorkDescription())
                .weeklySubmit(weeklySubmit)
                .workType(request.getWorkType())
                .status(SubmitStatus.NEW)
                .build();
        dailySubmitRepository.save(dailySubmit);
        saveAttachments(dailySubmit, request.getAttachments());
        // cap nhat so gio
//        weeklySubmit.setTotalHours(weeklySubmit.getTotalHours().add(request.getHoursWorked()));
        weeklySubmitRepository.save(weeklySubmit);

        // mapper
        return dailyMapper.toDailySubmitResponse(dailySubmit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DailySubmitResponse> getDailySubmitsByEmployeeAndDate(DailySubmitSearchRequest request) {
        LocalDate date = request.getDate();
        String userId = authService.getCurrentUserId();
        List<DailySubmit> dailySubmits = dailySubmitRepository.findByEmployeeIdAndDate(UUID.fromString(userId), date);
        return dailyMapper.toDailySubmitResponseList(dailySubmits);
    }

    @Override
    @Transactional(readOnly = true)
    public WeeklyTimeSheetResponse getWeeklyTimeSheet(DailySubmitWeekRequest request) {
        String userId = (request.getEmployeeId() != null )?(request.getEmployeeId().toString()):authService.getCurrentUserId();
        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();
//        if(LocalDate.now().isAfter(endDate) || startDate.isAfter(endDate)) {
//            throw new AppException(ErrorCode.DATE_INVALID);
//        }
        // gom nhom submit theo ngay
        List<DailySubmit> dailySubmitList = dailySubmitRepository.findWeeklySubmits(UUID.fromString(userId), startDate, endDate);
        Map<LocalDate, List<DailySubmitResponse>> dailyDetails = dailySubmitList.stream()
                .map(submit -> dailyMapper.toDailySubmitResponse(submit))
                .collect(Collectors.groupingBy(DailySubmitResponse::getDate));
        // tinh tong gio theo ngay
        Map<LocalDate, BigDecimal> dailyHours = dailySubmitList.stream()
                .collect(Collectors.groupingBy(
                        DailySubmit::getDate,
                        Collectors.reducing(BigDecimal.ZERO, DailySubmit::getHoursWorked, BigDecimal::add)
                ));
        // tinh tong gio ca tuan
        BigDecimal totalHours = dailySubmitList.stream()
                .map(DailySubmit::getHoursWorked)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // add status weekly
        SubmitStatus status = weeklySubmitRepository.findByEmployeeIdAndStartDate(UUID.fromString(userId), startDate)
                .map(WeeklySubmit::getStatus)
                .orElse(SubmitStatus.NEW);
        return WeeklyTimeSheetResponse.builder()
                .totalHoursOfWeek(totalHours)
                .dailyDetails(dailyDetails)
                .dailyTotalHours(dailyHours)
                .status(status)
                .build();
    }

    @Override
    @Transactional
    public DailySubmitResponse updateDailySubmit(UUID dailySubmitId, DailySubmitCreationRequest request) {
        DailySubmit dailySubmitExist = dailySubmitRepository.findById(dailySubmitId).orElseThrow(() -> new AppException(ErrorCode.DAILY_SUBMIT_NOT_FOUND));
        User employee = userRepository.findById(request.getEmployeeId()).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        Task task = taskRepository.findById(request.getTaskId()).orElseThrow(() -> new AppException(ErrorCode.TASK_NOT_FOUND));
        Project project =  projectRepository.findById(request.getProjectId()).orElseThrow(() -> new AppException(ErrorCode.PROJECT_NOT_FOUND));
        if(request.getDate().compareTo(dailySubmitExist.getDate()) != 0) {
            throw new AppException(ErrorCode.DATE_UPDATE_INVALID);
        }
        BigDecimal loggedHours = dailySubmitRepository.getHoursWorkedByEmployeeIdAndDate(request.getEmployeeId(), request.getDate());
        loggedHours = (loggedHours != null) ? loggedHours : BigDecimal.ZERO;
        BigDecimal newTotalHours = loggedHours.subtract(dailySubmitExist.getHoursWorked()).add(request.getHoursWorked());
        if (newTotalHours.compareTo(MAX_HOURS_PER_DAY) > 0) {
            throw new AppException(ErrorCode.HOURS_EXCEEDED);
        }
        // check xem co duoc mo sua k
        WeeklySubmit weeklySubmit = weeklySubmitRepository.findByDateAndEmployeeId(dailySubmitExist.getDate(), employee.getId())
                .orElseThrow(() -> new AppException(ErrorCode.WEEKLY_SUBMIT_NOT_FOUND));
        if (LocalDate.now().isAfter(weeklySubmit.getEndDate())) {
            boolean hasValidKey = unlockRequestRepository.hasValidUnlockKey(request.getEmployeeId(), weeklySubmit.getId(), LocalDateTime.now());
            if (!hasValidKey) {
                throw new AppException(ErrorCode.UNLOCK_KEY_NOT_FOUND);
            }
        }
        // cap nhat so gio
        weeklySubmit.setTotalHours(weeklySubmit.getTotalHours().subtract(dailySubmitExist.getHoursWorked()).add(request.getHoursWorked()));
        weeklySubmitRepository.save(weeklySubmit);

        dailySubmitExist.setEmployee(employee);
        dailySubmitExist.setTask(task);
        dailySubmitExist.setProject(project);
        dailySubmitExist.setHoursWorked(request.getHoursWorked());
        dailySubmitExist.setWorkDescription(request.getWorkDescription());
        dailySubmitExist.setWorkType(request.getWorkType());
        dailySubmitExist.setStatus(SubmitStatus.NEW);
        dailySubmitRepository.save(dailySubmitExist);
        saveAttachments(dailySubmitExist, request.getAttachments());

        return dailyMapper.toDailySubmitResponse(dailySubmitExist);
    }

    @Override
    public DailySubmitResponse deleteDailySubmit(UUID dailySubmitId) {
        DailySubmit dailySubmitexits = dailySubmitRepository.findByIdAndIsDeletedFalse(dailySubmitId).orElseThrow(
                () -> new AppException(ErrorCode.DAILY_SUBMIT_NOT_FOUND)
        );
        dailySubmitRepository.deleteById(dailySubmitId);
        return dailyMapper.toDailySubmitResponse(dailySubmitexits);
    }

    private void saveAttachments(DailySubmit dailySubmit, List<SubmitAttachmentRequest> attachments) {
        dailySubmit.getAttachments().clear();
        if (attachments == null || attachments.isEmpty()) {
            return;
        }

        List<SubmitAttachment> attachmentEntities = attachments.stream()
                .map(attachment -> SubmitAttachment.builder()
                        .fileName(attachment.getFileName())
                        .fileKey(attachment.getObjectKey())
                        .fileType(attachment.getContentType())
                        .fileSize(attachment.getFileSize())
                        .fileUrl(attachment.getFileUrl())
                        .submit(dailySubmit)
                        .build())
                .toList();

        dailySubmit.getAttachments().addAll(attachmentEntities);
        submitAttachmentRepository.saveAll(attachmentEntities);
    }
}
