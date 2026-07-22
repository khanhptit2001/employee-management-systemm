# User API cho FE

Tài liệu này mô tả các API liên quan đến `User` trong backend hiện tại, để FE tích hợp nhanh và đúng contract.

## Quy ước response chung

Tất cả API đều trả về wrapper:

```json
{
  "code": 200,
  "message": "Thong diep",
  "result": {}
}
```

- `code`: mã nghiệp vụ do backend trả về.
- `message`: thông điệp tiếng Việt.
- `result`: dữ liệu chính.

## Base URL

`/api/v1/users`

## Data types

- `UUID`: chuỗi định danh dạng UUID.
- `LocalDate`: chuỗi ngày theo format `YYYY-MM-DD`.

---

## 1. Tạo user

`POST /api/v1/users`

### Request body

```json
{
  "email": "user@example.com",
  "password": "12345678",
  "roleId": "7a1f2d0d-8d8f-4a1d-9c33-3f1b2c7f1111",
  "username": "user01"
}
```

### Field

- `email` bắt buộc, đúng định dạng email.
- `password` bắt buộc, tối thiểu 8 ký tự.
- `roleId` bắt buộc, là UUID của role gán ban đầu cho user.
- `username` không bắt buộc.

### Response `result`

```json
{
  "userId": "c1f7f6d6-1d91-4b55-9c8a-2f0b4c2c9c21",
  "avatar": null,
  "email": "user@example.com",
  "roleName": ["ADMIN"]
}
```

### Ghi chú

- Backend tự mã hóa password.
- User được tạo kèm 1 role ban đầu từ `roleId`.
- Nếu email đã tồn tại, backend trả lỗi `EMAIL_EXIST`.
- Nếu role không tồn tại, backend trả lỗi `ROLE_NOT_FOUND`.

---

## 2. Lấy danh sách user

`GET /api/v1/users`

### Query params

- `page` mặc định `0`
- `size` mặc định `10`
- `sortBy` mặc định `createdAt`
- `sortDir` mặc định `desc`
- `search` mặc định rỗng

### Ví dụ

`GET /api/v1/users?page=0&size=10&sortBy=createdAt&sortDir=desc&search=nam`

### Response `result`

```json
{
  "content": [
    {
      "userId": "c1f7f6d6-1d91-4b55-9c8a-2f0b4c2c9c21",
      "avatar": null,
      "email": "user@example.com",
      "roleName": ["ADMIN"]
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "last": true
}
```

### Ghi chú

- Nếu có `search`, backend lọc theo `email` hoặc `fullName`.
- Chỉ lấy user chưa bị xóa mềm (`isDeleted = false`).

---

## 3. Lấy thông tin cơ bản user theo ID

`GET /api/v1/users/base-infor/{userId}`

### Path param

- `userId`: UUID của user

### Response `result`

```json
{
  "userId": "c1f7f6d6-1d91-4b55-9c8a-2f0b4c2c9c21",
  "avatar": null,
  "email": "user@example.com",
  "roleName": ["ADMIN", "PM"]
}
```

### Ghi chú

- Backend lấy toàn bộ role hiện tại của user.

---

## 4. Lấy thông tin đầy đủ user theo ID

`GET /api/v1/users/infor/{userId}`

### Path param

- `userId`: UUID của user

### Response `result`

```json
{
  "id": "c1f7f6d6-1d91-4b55-9c8a-2f0b4c2c9c21",
  "email": "user@example.com",
  "username": "user01",
  "fullName": "Nguyen Van A",
  "phone": "0912345678",
  "avatar": null,
  "position": "Developer",
  "level": "Fresher",
  "birthday": "2000-01-01",
  "salaryLevel": "Level 1"
}
```

### Ghi chú

- Đây là API phù hợp để đổ dữ liệu vào màn chi tiết / edit profile.

---

## 5. Cập nhật user

`PUT /api/v1/users/{userId}`

### Path param

- `userId`: UUID của user cần cập nhật

### Request body

```json
{
  "email": "newuser@example.com",
  "username": "newuser01",
  "password": "newpassword123",
  "fullName": "Nguyen Van B",
  "phone": "0987654321",
  "avatar": "https://example.com/avatar.png",
  "birthday": "2000-01-01"
}
```

### Field

- Tất cả field đều có thể bỏ trống.
- `email` nếu có thì phải đúng định dạng.
- `username` độ dài 5-50 ký tự.
- `password` tối thiểu 8 ký tự.
- `fullName` độ dài 5-100 ký tự.
- `phone` phải là 10 hoặc 11 chữ số.
- `birthday` format `YYYY-MM-DD`.

### Response `result`

```json
{
  "userId": "c1f7f6d6-1d91-4b55-9c8a-2f0b4c2c9c21",
  "avatar": "https://example.com/avatar.png",
  "email": "newuser@example.com",
  "roleName": ["ADMIN"]
}
```

### Ghi chú

- Nếu gửi password mới trùng với password hiện tại, backend trả `PASSWORD_DUPLICATED`.
- API này không trả role mới, chỉ trả lại thông tin user detail.

---

## 6. Xóa user

`DELETE /api/v1/users/{userId}`

### Path param

- `userId`: UUID của user

### Response `result`

`null`

### Ví dụ

```json
{
  "code": 200,
  "message": "Xoa nguoi dung thanh cong!",
  "result": null
}
```

### Ghi chú

- Nếu user không tồn tại, backend trả `USER_NOT_FOUND`.

---

## 7. Gán role cho user

`POST /api/v1/users/assign-roles`

### Request body

```json
{
  "userId": "c1f7f6d6-1d91-4b55-9c8a-2f0b4c2c9c21",
  "roleIds": [
    "7a1f2d0d-8d8f-4a1d-9c33-3f1b2c7f1111",
    "9b2f5c1e-1d3a-4b8f-8d2a-1f2e3d4c5b6a"
  ]
}
```

### Field

- `userId` bắt buộc.
- `roleIds` là tập UUID role, không được rỗng.

### Response `result`

```json
{
  "id": "c1f7f6d6-1d91-4b55-9c8a-2f0b4c2c9c21",
  "email": "user@example.com",
  "username": "user01",
  "fullName": "Nguyen Van A",
  "phone": "0912345678",
  "status": "ACTIVE",
  "roles": [
    {
      "id": "7a1f2d0d-8d8f-4a1d-9c33-3f1b2c7f1111",
      "name": "ADMIN"
    }
  ]
}
```

### Ghi chú

- Backend sẽ xóa toàn bộ role cũ của user rồi gán lại danh sách mới.
- Nếu thiếu role hoặc role không hợp lệ, backend trả `USER_INVALID`.

---

## Mã lỗi cần xử lý ở FE

- `EMAIL_EXIST`: email đã tồn tại.
- `ROLE_NOT_FOUND`: không tìm thấy role.
- `USER_NOT_FOUND`: không tìm thấy user.
- `PASSWORD_DUPLICATED`: mật khẩu mới trùng mật khẩu cũ.
- `USER_INVALID`: danh sách role không hợp lệ.
- `EMAIL_INVALID`, `PASSWORD_INVALID`, `USERNAME_INVALID`, `FULLNAME_INVALID`, `PHONE_INVALID`: dữ liệu input không hợp lệ.

---

## Gợi ý mapping cho FE

- Màn danh sách user: dùng `GET /api/v1/users`.
- Màn chi tiết user: dùng `GET /api/v1/users/infor/{userId}`.
- Màn edit user: dùng `GET /api/v1/users/infor/{userId}` để đổ form, sau đó `PUT /api/v1/users/{userId}`.
- Màn phân quyền user: dùng `POST /api/v1/users/assign-roles`.

