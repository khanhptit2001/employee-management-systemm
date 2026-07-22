package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Request.PayrollRequest;
import com.example.employee_management.DTO.Request.PayrollBatchRequest;
import com.example.employee_management.DTO.Response.PagedResponse;
import com.example.employee_management.DTO.Response.PayrollResponse;
import com.example.employee_management.Entity.DailySubmit;
import com.example.employee_management.Entity.Fine;
import com.example.employee_management.Entity.Payroll;
import com.example.employee_management.Entity.SalaryLevel;
import com.example.employee_management.Entity.User;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Enum.FineStatus;
import com.example.employee_management.Enum.PayrollStatus;
import com.example.employee_management.Enum.SubmitStatus;
import com.example.employee_management.Exception.AppException;
import com.example.employee_management.Mapper.PayrollMapper;
import com.example.employee_management.Repository.DailySubmitRepository;
import com.example.employee_management.Repository.FineRepository;
import com.example.employee_management.Repository.PayrollRepository;
import com.example.employee_management.Repository.UserRepository;
import com.example.employee_management.Service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PayrollServiceImpl implements PayrollService {
    private final PayrollRepository payrollRepository;
    private final PayrollMapper payrollMapper;
    private final UserRepository userRepository;
    private final DailySubmitRepository dailySubmitRepository;
    private final FineRepository fineRepository;

    @Override
    public PagedResponse<PayrollResponse> getAllPayrolls(int page, int size, String sortBy, String sortDir, Integer month, Integer year) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Payroll> payrollPage = (month != null && year != null)
                ? payrollRepository.findByMonthAndYearAndIsDeletedFalse(month, year, pageable)
                : payrollRepository.findByIsDeletedFalse(pageable);

        return PagedResponse.<PayrollResponse>builder()
                .content(payrollMapper.toResponseList(payrollPage.getContent()))
                .page(payrollPage.getNumber())
                .size(payrollPage.getSize())
                .totalElements(payrollPage.getTotalElements())
                .totalPages(payrollPage.getTotalPages())
                .last(payrollPage.isLast())
                .build();
    }

    @Override
    @Transactional
    public PayrollResponse createPayroll(PayrollRequest request) {
        if (payrollRepository.existsByEmployeeIdAndMonthAndYearAndIsDeletedFalse(request.getEmployeeId(), request.getMonth(), request.getYear())) {
            throw new AppException(ErrorCode.PAYROLL_EXIST);
        }

        Payroll payroll = buildPayrollSnapshot(request.getEmployeeId(), request.getMonth(), request.getYear());
        payroll.setPaymentStatus(PayrollStatus.Processing);
        return toResponse(payrollRepository.save(payroll));
    }

    @Override
    @Transactional
    public PagedResponse<PayrollResponse> createPayrollForAllEmployees(PayrollBatchRequest request, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> employeePage = userRepository.findByIsDeletedFalse(pageable);

        List<PayrollResponse> payrolls = employeePage.getContent().stream()
                .filter(employee -> employee.getSalaryLevel() != null)
                .map(employee -> resolveOrCreatePayroll(employee.getId(), request.getMonth(), request.getYear()))
                .toList();

        return PagedResponse.<PayrollResponse>builder()
                .content(payrolls)
                .page(employeePage.getNumber())
                .size(employeePage.getSize())
                .totalElements(employeePage.getTotalElements())
                .totalPages(employeePage.getTotalPages())
                .last(employeePage.isLast())
                .build();
    }

    private PayrollResponse resolveOrCreatePayroll(UUID employeeId, Integer month, Integer year) {
        return payrollRepository.findByEmployeeIdAndMonthAndYearAndIsDeletedFalse(employeeId, month, year)
                .map(this::toResponse)
                .orElseGet(() -> {
                    Payroll payroll = buildPayrollSnapshot(employeeId, month, year);
                    payroll.setPaymentStatus(PayrollStatus.Processing);
                    return toResponse(payrollRepository.save(payroll));
                });
    }

    @Override
    public List<PayrollResponse> getPayrollByUserId(UUID userId) {
        List<Payroll> payroll = payrollRepository.findByEmployeeIdAndIsDeletedFalse(userId);
        if (payroll.isEmpty()) {
            throw new AppException(ErrorCode.PAYROLL_NOT_FOUND);
        }
        return payroll.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public PayrollResponse updatePayroll(UUID id, PayrollRequest request) {
        Payroll payroll = payrollRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.PAYROLL_NOT_FOUND));

        if (payroll.getPaymentStatus() == PayrollStatus.Paid) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }

        payrollRepository.findByEmployeeIdAndMonthAndYearAndIsDeletedFalse(
                request.getEmployeeId(), request.getMonth(), request.getYear()
        ).filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new AppException(ErrorCode.PAYROLL_EXIST);
                });

        Payroll recalculated = buildPayrollSnapshot(request.getEmployeeId(), request.getMonth(), request.getYear());
        payrollMapper.update(payroll, request);
        payroll.setEmployee(recalculated.getEmployee());
        payroll.setMonth(recalculated.getMonth());
        payroll.setYear(recalculated.getYear());
        payroll.setTotalApprovedHours(recalculated.getTotalApprovedHours());
        payroll.setHourlyRateAtTime(recalculated.getHourlyRateAtTime());
        payroll.setBaseSalaryAtTime(recalculated.getBaseSalaryAtTime());
        payroll.setGrossSalary(recalculated.getGrossSalary());
        payroll.setTotalFines(recalculated.getTotalFines());
        payroll.setNetSalary(recalculated.getNetSalary());

        return toResponse(payrollRepository.save(payroll));
    }

    @Override
    @Transactional
    public PayrollResponse changePayrollStatus(UUID id, PayrollStatus status) {
        Payroll payroll = payrollRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.PAYROLL_NOT_FOUND));

        payroll.setPaymentStatus(status);
        if (status == PayrollStatus.Paid) {
            payroll.setPaidAt(LocalDateTime.now());
        }

        Payroll saved = payrollRepository.save(payroll);
        if (status == PayrollStatus.Paid) {
            finalizeFinePayments(saved);
            saved = payrollRepository.save(saved);
        }
        return toResponse(saved);
    }

    @Override
    @Transactional
    public PayrollResponse deletePayroll(UUID id) {
        Payroll payroll = payrollRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new AppException(ErrorCode.PAYROLL_NOT_FOUND));
        payroll.setDeleted(true);
        return toResponse(payrollRepository.save(payroll));
    }

    private Payroll buildPayrollSnapshot(UUID employeeId, Integer month, Integer year) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        SalaryLevel salaryLevel = employee.getSalaryLevel();
        if (salaryLevel == null) {
            throw new AppException(ErrorCode.SALARY_LEVEL_NOT_FOUND);
        }

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(23, 59, 59, 999_999_999);

        BigDecimal totalApprovedHours = dailySubmitRepository
                .findByEmployeeIdAndStatusAndDateBetweenAndIsDeletedFalse(
                        employee.getId(),
                        SubmitStatus.APPROVED,
                        startDate,
                        endDate
                )
                .stream()
                .map(DailySubmit::getHoursWorked)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Fine> unpaidFines = fineRepository.findByEmployeeIdAndStatusAndCreatedAtBetween(
                employee.getId(),
                FineStatus.UNPAID,
                startTime,
                endTime
        );

        BigDecimal totalFines = unpaidFines.stream()
                .map(Fine::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal hourlyRateAtTime = salaryLevel.getHourlyRate(); // luong 1h
        BigDecimal baseSalaryAtTime = salaryLevel.getBaseSalary() != null ? salaryLevel.getBaseSalary() : BigDecimal.ZERO;
        BigDecimal grossSalary = baseSalaryAtTime.add(hourlyRateAtTime.multiply(totalApprovedHours)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netSalary = grossSalary.subtract(totalFines).setScale(2, RoundingMode.HALF_UP);

        return Payroll.builder()
                .employee(employee)
                .month(month)
                .year(year)
                .totalApprovedHours(totalApprovedHours.setScale(2, RoundingMode.HALF_UP))
                .hourlyRateAtTime(hourlyRateAtTime.setScale(2, RoundingMode.HALF_UP))
                .baseSalaryAtTime(baseSalaryAtTime.setScale(2, RoundingMode.HALF_UP))
                .grossSalary(grossSalary)
                .totalFines(totalFines.setScale(2, RoundingMode.HALF_UP))
                .netSalary(netSalary)
                .build();
    }

    private void finalizeFinePayments(Payroll payroll) {
        YearMonth yearMonth = YearMonth.of(payroll.getYear(), payroll.getMonth());
        LocalDateTime startTime = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endTime = yearMonth.atEndOfMonth().atTime(23, 59, 59, 999_999_999);

        List<Fine> unpaidFines = fineRepository.findByEmployeeIdAndStatusAndCreatedAtBetween(
                payroll.getEmployee().getId(),
                FineStatus.UNPAID,
                startTime,
                endTime
        );

        if (unpaidFines.isEmpty()) {
            return;
        }

        LocalDateTime paidAt = payroll.getPaidAt() != null ? payroll.getPaidAt() : LocalDateTime.now();
        unpaidFines.forEach(fine -> {
            fine.setStatus(FineStatus.PAID);
            fine.setPaidAt(paidAt);
        });
        fineRepository.saveAll(unpaidFines);
    }

    private PayrollResponse toResponse(Payroll payroll) {
        return payrollMapper.toResponse(payroll);
    }
}
