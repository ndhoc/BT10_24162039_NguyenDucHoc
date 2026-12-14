# BT10 · JWT với Nimbus

Project giữ giao diện cửa hàng (trang chủ, danh mục, chi tiết sản phẩm) và chạy một luồng xác thực JWT stateless. Java 21, Spring Boot 4, H2, Spring Security và Nimbus JOSE + JWT. Mở `http://localhost:8088/` sau khi chạy `.\mvnw.cmd spring-boot:run` trên Windows; đăng nhập ở `/login` và đăng ký ở `/register`. Đổi cổng bằng biến `SERVER_PORT`.

Đặt `JWT_SECRET_KEY` dài ít nhất 32 byte khi chạy ngoài môi trường bài tập. Access token HS256 có hạn 1 giờ; refresh token có hạn 7 ngày. Mật khẩu lưu bằng BCrypt. Cấu hình hiện hành nằm trong `src/main/resources/application.yml`; entry point là `com.nguyenduchoc.bt10.Bt10Application`.

| Phương thức | Đường dẫn | Quyền |
| --- | --- | --- |
| POST | `/auth/signup` | Công khai |
| POST | `/auth/login` | Công khai |
| POST | `/auth/refresh` | Refresh token còn hiệu lực |
| POST | `/auth/revoke` | Refresh token cần thu hồi |
| GET | `/users/me` | Bearer JWT |
| GET | `/users` | Bearer JWT của ADMIN |

Ví dụ đăng nhập: `{"email":"user@example.test","password":"UserDemo123!"}`. Phản hồi có `token`, `refreshToken` và `expiresInSeconds`; gửi `Authorization: Bearer <token>` cho các API được bảo vệ. Gửi `{"refreshToken":"..."}` đến `/auth/refresh` để nhận cặp token mới, hoặc đến `/auth/revoke` để thu hồi phiên. Refresh làm vô hiệu access token và refresh token cũ ngay lập tức; revoke trả 204 và làm vô hiệu cả hai. Refresh token chỉ được lưu dạng SHA-256 trong bảng `auth_sessions`. Tài khoản mới tạo qua `/auth/signup` có vai trò USER.

| Vai trò | Email | Mật khẩu dùng thử |
| --- | --- | --- |
| ADMIN | `admin@example.test` | `AdminDemo123!` |
| USER | `user@example.test` | `UserDemo123!` |
| USER | `an@example.test` | `AnDemo123!` |
| USER | `binh@example.test` | `BinhDemo123!` |
| USER | `chi@example.test` | `ChiDemo123!` |

Các tài khoản mẫu chỉ được tạo nếu chưa có trong H2. Database nằm ở `data/bt10.mv.db` và giữ trạng thái token qua lần khởi động lại. Đăng nhập bằng **email**.

Ứng dụng chạy một luồng JWT/Nimbus; các package bài tập cũ không tham gia bản build.

## Cấu trúc source

- `src/main/java/com/nguyenduchoc/bt10/controller`: route web và API.
- `src/main/java/com/nguyenduchoc/bt10/data`: dữ liệu mẫu và catalog; JSON sản phẩm ở `src/main/resources/data`.
- `src/main/java/com/nguyenduchoc/bt10/dto`: request và response của API.
- `src/main/java/com/nguyenduchoc/bt10/mapper`: chuyển entity sang response DTO.
- `src/main/java/com/nguyenduchoc/bt10/service`: JWT, tài khoản và vòng đời token.
- `src/main/java/com/nguyenduchoc/bt10/repository`: truy cập database.
- `src/main/java/com/nguyenduchoc/bt10/entity`: bảng người dùng, vai trò và phiên token.
- `src/main/java/com/nguyenduchoc/bt10/security`: filter kiểm tra Bearer token.
- `src/main/java/com/nguyenduchoc/bt10/config`: Spring Security và cấu hình cửa hàng.
- `src/main/resources/templates`: trang Thymeleaf; `static`: CSS, JavaScript và ảnh.
