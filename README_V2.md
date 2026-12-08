# PTIT Arena 2.0 – bản nâng cấp thử nghiệm

Giữ React/Vite, Java 21/Spring Boot, MySQL, Redis, Kafka và các module thi đấu cũ. Bổ sung landing page, đăng ký/đăng nhập, dashboard responsive, thư viện bài học, đóng góp và kiểm duyệt. Spring Security + BCrypt + CSRF + Redis session; API admin yêu cầu ADMIN. Nội dung bài học là văn bản thuần, không render HTML.

## Chạy local (Windows PowerShell, Docker Desktop đang chạy)

```powershell
Copy-Item .env.example .env
# Sửa các mật khẩu trong .env thành giá trị riêng trước khi chạy
docker compose up -d --build
docker compose logs -f api
```
Mở http://localhost. Đăng ký một tài khoản mới (username ASCII 3–32 ký tự, mật khẩu ít nhất 10 ký tự). Tài khoản guest cũ không thể đăng nhập hoặc tự nhận lại; cần quy trình xác minh/migration riêng.

## Cấp Admin (chỉ người quản trị DB)
Đăng ký tài khoản mới, ví dụ `arena_admin`, sau đó:
```powershell
docker compose exec mysql mysql -u arena -p arena
```
Nhập mật khẩu MYSQL_PASSWORD trong .env, rồi chạy SQL:
```sql
UPDATE arena_user SET role='ADMIN' WHERE username='arena_admin' AND password_hash IS NOT NULL;
```
Đăng xuất rồi đăng nhập lại. Không có mật khẩu admin mặc định. Không cấp quyền admin qua giao diện đăng ký.

## Kiểm thử thủ công cần thực hiện
- Chưa đăng nhập: API /api/me và /api/lessons phải trả 401.
- USER: truy cập /api/admin/lessons phải trả 403; tạo bài học trạng thái PENDING; không xuất hiện trong thư viện.
- ADMIN: duyệt bài, sửa nội dung, ẩn bài; kiểm tra thư viện của USER.
- POST thiếu CSRF phải bị từ chối; đăng xuất rồi truy cập API phải thất bại.
- Kiểm tra truy cập submission, duel, quiz của người khác; gửi lại câu hỏi quiz đã trả lời.
- Kiểm tra giao diện ở desktop và mobile; kiểm tra toàn bộ luồng thi đấu cũ.

## Giới hạn và điều kiện trước production
Bản nâng cấp chưa được kiểm thử tích hợp trong môi trường Docker/MySQL/Redis/Kafka. Không triển khai công khai ngay. Cần HTTPS và SESSION_SECURE=true, cấu hình proxy tin cậy, kiểm tra CSRF/session đa replica, giới hạn quota submit theo tài khoản, audit log, email verification/reset password, MFA admin, thu hồi session khi đổi quyền, backup/restore, pagination, kiểm thử bảo mật và cập nhật dependency. Worker có Docker socket quyền cao: phải chạy trên máy riêng, dùng sandbox mạnh hơn (gVisor/microVM), giới hạn output và tổng tài nguyên. Kiểm tra tính nhất quán matchmaking, Elo và Redis/DB khi chạy nhiều replica. k6 và CI cũ cần cập nhật cho luồng xác thực mới; không dùng số liệu hiệu năng giả định làm thành tích. Các tính năng quản lý user, giải đấu, AI, thanh toán chưa được xây dựng. Không xóa volume dữ liệu cũ; sao lưu trước khi Flyway chạy V3.
