package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Request.PayrollRequest;
import com.example.employee_management.DTO.Response.PayrollResponse;
import com.example.employee_management.Entity.Payroll;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PayrollMapper {
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "totalApprovedHours", ignore = true)
    @Mapping(target = "hourlyRateAtTime", ignore = true)
    @Mapping(target = "baseSalaryAtTime", ignore = true)
    @Mapping(target = "grossSalary", ignore = true)
    @Mapping(target = "totalFines", ignore = true)
    @Mapping(target = "netSalary", ignore = true)
    @Mapping(target = "paidAt", ignore = true)
    Payroll toEntity(PayrollRequest request);

    @Mapping(source = "employee.id", target = "employeeId")
    @Mapping(source = "employee.fullName", target = "employeeName")
    @Mapping(source = "employee.email", target = "employeeEmail")
    @Mapping(source = "employee.salaryLevel.levelName", target = "salaryLevelName")
    PayrollResponse toResponse(Payroll payroll);

    List<PayrollResponse> toResponseList(List<Payroll> payrolls);

    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "totalApprovedHours", ignore = true)
    @Mapping(target = "hourlyRateAtTime", ignore = true)
    @Mapping(target = "baseSalaryAtTime", ignore = true)
    @Mapping(target = "grossSalary", ignore = true)
    @Mapping(target = "totalFines", ignore = true)
    @Mapping(target = "netSalary", ignore = true)
    @Mapping(target = "paidAt", ignore = true)
    void update(@MappingTarget Payroll payroll, PayrollRequest request);
}
