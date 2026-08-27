package com.example.employee_management.Enum;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    // Loi chung
    UNCATEGORIZED_EXCEPTION(9999, "Loi khong xac dinh", HttpStatus.INTERNAL_SERVER_ERROR),
    UNAUTHENTICATED(9998, "Chua xac thuc", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(9997, "Khong duoc uy quyen", HttpStatus.FORBIDDEN),
    INVALID_KEY(9996, "Dau vao khong hop le", HttpStatus.BAD_REQUEST),
    TOKEN_INVALID(9995, "Token khong hop le", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED(9994, "Token da het han", HttpStatus.UNAUTHORIZED),
    TOO_MANY_REQUESTS(9993, "Qua nhieu yeu cau trong thoi gian ngan", HttpStatus.TOO_MANY_REQUESTS),
    // Loi ton tai
    USER_EXIST(1001, "Nguoi dung da ton tai", HttpStatus.CONFLICT),
    USERNAME_EXIST(1002, "Username da ton tai", HttpStatus.CONFLICT),
    EMAIL_EXIST(1003, "Email da ton tai", HttpStatus.CONFLICT),
    ROLE_EXIST(1004, "Role da ton tai", HttpStatus.CONFLICT),
    PROJECT_EXIST(1005, "Project da ton tai", HttpStatus.CONFLICT),
    TASK_EXIST(1006, "Task da ton tai", HttpStatus.CONFLICT),
    WEEKLY_SUBMIT_ALREADY_EXISTS(1007, "Weekly submit da ton tai", HttpStatus.CONFLICT),
    UNLOCK_REQUEST_ALREADY_EXISTS(1008, "Yeu cau mo khoa da ton tai", HttpStatus.CONFLICT),
    PERMISSION_EXIST(1009, "Permission da ton tai", HttpStatus.CONFLICT),
    FINE_EXIST(1010, "Fine da ton tai", HttpStatus.CONFLICT),

    // Loi khong hop le
    DISPLAYNAME_INVALID(2001, "Ten hien thi phai toi thieu 10 ky tu", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(2002, "Username phai toi thieu 10 ky tu", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(2003, "Password chua du manh", HttpStatus.BAD_REQUEST),
    EMAIL_INVALID(2004, "Email khong hop le", HttpStatus.BAD_REQUEST),
    PAGE_SIZE_INVALID(1015, "Page size phai lon hon 0", HttpStatus.BAD_REQUEST),
    PAGE_INDEX_INVALID(1016, "Page index phai lon hon hoac bang 0", HttpStatus.BAD_REQUEST),
    DATE_INVALID(1017, "Ngay submit khong duoc lon hon ngay hien tai", HttpStatus.BAD_REQUEST),
    HOURS_EXCEEDED(1018, "Tong so gio submit trong ngay khong duoc vuot qua 24 gio", HttpStatus.BAD_REQUEST),
    DATE_UPDATE_INVALID(1019, "Ngay update submit khong duoc thay doi", HttpStatus.BAD_REQUEST),
    PERMISSION_INVALID(1020, "Permission khong hop le", HttpStatus.BAD_REQUEST),
    USER_INVALID(1021, "User khong hop le", HttpStatus.BAD_REQUEST),

    // Loi khong duoc null
    DISPLAYNAME_NOT_NULL(3001, "Ten hien thi khong duoc de trong", HttpStatus.BAD_REQUEST),
    USERNAME_NOT_NULL(3002, "Username khong duoc de trong", HttpStatus.BAD_REQUEST),
    PASSWORD_NOT_NULL(3003, "Password khong duoc de trong", HttpStatus.BAD_REQUEST),
    EMAIL_NOT_NULL(3004, "Email khong duoc de trong", HttpStatus.BAD_REQUEST),
    REFRESH_TOKEN_NOT_NULL(3005, "Refresh token khong duoc de trong", HttpStatus.BAD_REQUEST),

    // Loi khong tim thay
    USER_NOT_FOUND(4001, "Khong tim thay User", HttpStatus.NOT_FOUND),
    ROLE_NOT_FOUND(4002, "Khong tim thay Role", HttpStatus.NOT_FOUND),
    PROJECT_NOT_FOUND(4003, "Khong tim thay Project", HttpStatus.NOT_FOUND),
    TASK_NOT_FOUND(4004, "Khong tim thay Task", HttpStatus.NOT_FOUND),
    PERMISSION_NOT_FOUND(4009, "Khong tim thay Permission", HttpStatus.NOT_FOUND),
    WEEKLY_SUBMIT_NOT_FOUND(4006, "Khong tim thay Weekly Submit", HttpStatus.NOT_FOUND),
    UNLOCK_REQUEST_NOT_FOUND(4007, "Khong tim thay yeu cau mo khoa", HttpStatus.NOT_FOUND),
    DAILY_SUBMIT_NOT_FOUND(4008, "Khong tim thay daily submit", HttpStatus.NOT_FOUND),
    ATTACHMENT_NOT_FOUND(4014, "Khong tim thay attachment", HttpStatus.NOT_FOUND),
    FINE_NOT_FOUND(4010, "Khong tim thay Fine", HttpStatus.NOT_FOUND),
    PAYROLL_NOT_FOUND(4011, "Khong tim thay Payroll", HttpStatus.NOT_FOUND),
    SALARY_LEVEL_NOT_FOUND(4012, "Khong tim thay Salary Level", HttpStatus.NOT_FOUND),

    // Loi khac
    UNLOCK_KEY_NOT_FOUND(4005, "Da qua han dien log.", HttpStatus.BAD_REQUEST),
    PASSWORD_DUPLICATED(5001, "Mat khau moi khong duoc trung mat khau cu", HttpStatus.BAD_REQUEST),
    WRONG_PASSWORD(5002, "Mat khau khong chinh xac", HttpStatus.BAD_REQUEST),
    INVALID_UUID(5003, "Dinh dang du lieu yeu cau khong hop le", HttpStatus.BAD_REQUEST),
    ID_DUPLICATED(5004, "Cac ID khong duoc trung nhau", HttpStatus.BAD_REQUEST),
    ID_NULL(5005, "ID khong duoc de trong", HttpStatus.BAD_REQUEST),
    DAILY_SUBMIT_REQUIRED(5006, "Tuan submit chua co ban ghi daily nao", HttpStatus.BAD_REQUEST),
    FINE_INVALID_RELATION(5007, "Employee khong khop voi unlock request", HttpStatus.BAD_REQUEST),
    SALARY_LEVEL_EXIST(5008, "Salary level da ton tai", HttpStatus.CONFLICT),
    PAYROLL_EXIST(5009, "Payroll da ton tai", HttpStatus.CONFLICT),
    CRON_JOB_NOT_FOUND(4013, "Khong tim thay Cron Job", HttpStatus.NOT_FOUND);

    private int code;
    private String message;
    private HttpStatusCode statusCode;

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
}
