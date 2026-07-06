package com.example.employee_management.DTO.Response;

import com.example.employee_management.Enum.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleDetailResponse {
    private UUID id;
    private String email;
    private String username;
    private String fullName;
    private String phone;
    private UserStatus status;

    // Danh sách các Role mà User này đang nắm giữ
    private Set<RoleInfoResponse> roles;
}
