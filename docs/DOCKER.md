# Chạy ứng dụng với Docker

1. Tạo file cấu hình cục bộ: `cp .env.example .env`.
2. Cập nhật các giá trị bí mật trong `.env`, đặc biệt là `DB_PASSWORD`, hai khóa JWT và tài khoản admin.
3. Khởi động toàn bộ hệ thống: `docker compose up --build`.

API có tại `http://localhost:8080` (hoặc cổng trong `APP_PORT`). Docker Compose tự khởi tạo PostgreSQL, Redis và chạy Flyway migrations khi ứng dụng khởi động.

Chạy nền bằng `docker compose up -d --build`; dừng dịch vụ bằng `docker compose down`. Dữ liệu PostgreSQL/Redis được lưu trong Docker volumes. Để xóa cả dữ liệu cục bộ, chạy `docker compose down -v`.
