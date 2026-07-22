package com.example.employee_management.Mapper;

import com.example.employee_management.DTO.Request.UserCreationRequest;
import com.example.employee_management.DTO.Request.UserUpdateRequest;
import com.example.employee_management.DTO.Response.UserDetailResponse;
import com.example.employee_management.DTO.Response.UserResponseBase;
import com.example.employee_management.DTO.Response.UserResponseFullInfor;
import com.example.employee_management.Entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {
//    @Mapping(target = "role", ignore = true)
    @Mapping(target = "password", ignore = true) // Sẽ mã hóa mật khẩu riêng ở Service để bảo mật
    User toEntity(UserCreationRequest request);

    @Mapping(source = "id", target = "userId")
//    @Mapping(source = "role.name", target = "roleName")
    UserDetailResponse toUserDetailResponse(User user);

    @Mapping(source = "id", target = "userId")
    UserResponseBase toUserBaseResponse(User user);

    List<UserDetailResponse> toUserDetailResponseList(List<User> userList);

    @Mapping(target = "password", ignore = true)
    void update(@MappingTarget User user, UserUpdateRequest request);

    @Mapping(source = "salaryLevel.id", target = "salaryLevel")
    UserResponseFullInfor toUserResponseFullInfor(User user);
}
