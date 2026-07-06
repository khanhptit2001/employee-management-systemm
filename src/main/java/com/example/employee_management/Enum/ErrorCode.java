package com.example.employee_management.Enum;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    // Loi chung
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi không xác định", HttpStatus.INTERNAL_SERVER_ERROR),
    UNAUTHENTICATED(9998, "Chưa xác thực", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(9997, "Không được ủy quyền", HttpStatus.FORBIDDEN),
    INVALID_KEY(9996, "Đầu vào không hợp lệ", HttpStatus.BAD_REQUEST),

    // Loi ton tai (Dùng 409 CONFLICT)
    USER_EXIST(1001, "Người dùng đã tồn tại", HttpStatus.CONFLICT),
    USERNAME_EXIST(1002, "Username đã tồn tại", HttpStatus.CONFLICT),
    EMAIL_EXIST(1003, "Email đã tồn tại", HttpStatus.CONFLICT),
    ROLE_EXIST(1004, "Role đã tồn tại", HttpStatus.CONFLICT),
    PROJECT_EXIST(1005, "Project đã tồn tại", HttpStatus.CONFLICT),
    TASK_EXIST(1006, "Task đã tồn tại", HttpStatus.CONFLICT),
    WEEKLY_SUBMIT_ALREADY_EXISTS(1007, "Weekly submit đã tồn tại", HttpStatus.CONFLICT),
    UNLOCK_REQUEST_ALREADY_EXISTS(1008, "Yêu cầu mở khóa đã tồn tại", HttpStatus.CONFLICT),
    PERMISSION_EXIST(1009, "Permission đã tồn tại", HttpStatus.CONFLICT),

    // Loi khong hop le (400 BAD_REQUEST)
    DISPLAYNAME_INVALID(2001, "Tên hiển thị phải tối thiểu 10 ký tự", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(2002, "Username phải tối thiểu 10 ký tự", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(2003, "Password phải tối thiểu 8 ký tự", HttpStatus.BAD_REQUEST),
    EMAIL_INVALID(2004, "Email không hợp lệ", HttpStatus.BAD_REQUEST),
    PAGE_SIZE_INVALID(1015, "Page size phải lớn hơn 0", HttpStatus.BAD_REQUEST),
    PAGE_INDEX_INVALID(1016, "Page index phải lớn hơn hoặc bằng 0", HttpStatus.BAD_REQUEST),
    DATE_INVALID(1017, "Ngày submit không được lớn hơn ngày hiện tại", HttpStatus.BAD_REQUEST),
    HOURS_EXCEEDED(1018, "Tổng số giờ submit trong ngày không được vượt qua 24 giờ", HttpStatus.BAD_REQUEST),
    DATE_UPDATE_INVALID(1019, "Ngày update submit không được thay đổi", HttpStatus.BAD_REQUEST),
    PERMISSION_INVALID(1020, "Permission không hợp lệ", HttpStatus.BAD_REQUEST),
    USER_INVALID(1021,"User khong hop le", HttpStatus.BAD_REQUEST),
    // Loi khong dc null (400 BAD_REQUEST)
    DISPLAYNAME_NOT_NULL(3001, "Tên hiển thị không được để trống", HttpStatus.BAD_REQUEST),
    USERNAME_NOT_NULL(3002, "Username không được để trống", HttpStatus.BAD_REQUEST),
    PASSWORD_NOT_NULL(3003, "Password không được để trống", HttpStatus.BAD_REQUEST),
    EMAIL_NOT_NULL(3004, "Email không được để trống", HttpStatus.BAD_REQUEST),

    // Loi khong tim thay (404 NOT_FOUND)
    USER_NOT_FOUND(4001, "Không tìm thấy User", HttpStatus.NOT_FOUND),
    ROLE_NOT_FOUND(4002, "Không tìm thấy Role", HttpStatus.NOT_FOUND),
    PROJECT_NOT_FOUND(4003, "Không tìm thấy Project", HttpStatus.NOT_FOUND),
    TASK_NOT_FOUND(4004, "Không tìm thấy Task", HttpStatus.NOT_FOUND),
    PERMISSION_NOT_FOUND(4009, "Không tìm thấy Permission", HttpStatus.NOT_FOUND),
    WEEKLY_SUBMIT_NOT_FOUND(4006, "Không tìm thấy Weekly Submit", HttpStatus.NOT_FOUND),
    UNLOCK_REQUEST_NOT_FOUND(4007, "Không tìm thấy yêu cầu mở khóa", HttpStatus.NOT_FOUND),
    DAILY_SUBMIT_NOT_FOUND(4008, "Không tìm thấy daily submit", HttpStatus.NOT_FOUND),

    // Sửa UNLOCK_KEY_NOT_FOUND thành BAD_REQUEST vì bản chất là quá hạn dữ liệu đầu vào
    UNLOCK_KEY_NOT_FOUND(4005, "Đã quá hạn điền log.", HttpStatus.BAD_REQUEST),

    // Loi khac
    PASSWORD_DUPLICATED(5001, "Mật khẩu mới không được trùng mật khẩu cũ", HttpStatus.BAD_REQUEST),
    WRONG_PASSWORD(5002, "Mật khẩu không chính xác", HttpStatus.BAD_REQUEST),
    INVALID_UUID(5003, "Định dạng dữ liệu yêu cầu không hợp lệ", HttpStatus.BAD_REQUEST), // Sửa message text dev
    ID_DUPLICATED(5004, "Các ID không được trùng nhau", HttpStatus.BAD_REQUEST),
    ID_NULL(5005, "ID không được để trống", HttpStatus.BAD_REQUEST),
    DAILY_SUBMIT_REQUIRED(5006, "Tuần submit chưa có bản ghi daily nào", HttpStatus.BAD_REQUEST);
    ;
    private int code;
    private String message;
    private HttpStatusCode statusCode;
    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
}
