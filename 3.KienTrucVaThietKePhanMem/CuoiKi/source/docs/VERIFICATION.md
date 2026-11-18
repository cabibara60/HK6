# Biên bản kiểm chứng source

Ngày: **18/11/2026**. Môi trường: Windows, JDK 21.0.8, Maven cài cùng IntelliJ, Node 22.23.5. Kiểm tra thực tế tại máy phát triển, không phải kết quả CI hoặc Docker giả định.

| Hạng mục | Kết quả |
|---|---|
| `mvn -B -ntp verify` | BUILD SUCCESS; tạo executable JAR |
| `BookingIntegrationTest` | 15 ca H2 đạt, 0 lỗi |
| `PostgresBookingIntegrationTest` | 15 ca bị skip vì không có Docker daemon |
| `npm test` | 2 ca đạt: múi giờ Việt Nam và mốc đổi/hủy |
| `npm run build` | TypeScript + Vite build thành công |
| `npm audit --omit=dev --audit-level=high` | 0 lỗ hổng được nguồn audit báo cáo cho dependencies production tại lần chạy |
| Smoke HTTP qua `http://127.0.0.1:5173` | Đăng ký, session/CSRF, phân quyền/sở hữu, xe, lịch, idempotency, xác nhận, phân công, trạng thái sai, hủy, thống kê, logout đều đạt |
| Trình duyệt Orca | Mở được giao diện React chạy với backend demo thật |

Đã thao tác trực tiếp trên trình duyệt: đăng nhập khách, chọn xe/dịch vụ/giờ, xác nhận đặt lịch, mở danh sách và chi tiết. FE hiển thị đúng mã lịch, snapshot giá, trạng thái và lịch sử từ BE.

Ảnh kiểm tra thực tế: [tổng quan desktop](screenshots/dashboard.png), [đặt lịch](screenshots/booking.png), [chi tiết desktop](screenshots/appointment-desktop.png) và [chi tiết mobile 390 × 844](screenshots/appointment-mobile.png). Đã kiểm tra bố cục mobile, nội dung chi tiết và nút đăng xuất. Ảnh được chụp trong phiên H2 demo; dữ liệu phiên đó mất khi BE khởi động lại.

## Nội dung bộ kiểm thử backend

Bao phủ giữ slot và snapshot, replay idempotency/xung đột payload, xe không được trùng lịch, đổi lịch thất bại rollback, hủy trả slot và phiên bản cũ, giới hạn hai giờ, giá lịch cũ không đổi theo danh mục, khung giờ nghỉ và dịch vụ không hợp lệ, truy cập lịch khác chủ, hai request tranh khoang cuối, phân công kỹ thuật viên/chuyển trạng thái và HTTP CSRF/phân quyền/đăng ký không cho tự chọn role.

Đã gặp và sửa khác biệt JDBC: khi không chỉ định tên cột, H2 trả nhiều generated columns gồm timestamp khiến `GeneratedKeyHolder.getKey()` lỗi. Hai đường insert dùng generated key đã chỉ định rõ `new String[]{"id"}`. Bộ H2 sau sửa đạt.

Ca thứ 15 kiểm tra thời gian tìm slot theo vai trò. Trước sửa, cùng mốc 08:00, lễ tân cũng chỉ thấy slot từ 10:00 như khách; kiểm thử HTTP thất bại. Sau sửa, API lấy vai trò từ principal: lễ tân thấy slot từ hiện tại, khách vẫn phải đặt trước hai giờ. Toàn bộ 15 ca H2 đạt. Lúc đóng gói lại, Windows khóa JAR đang chạy; đã dừng đúng tiến trình demo của tác vụ và chạy lại `mvn verify` thành công, không xóa cache.

## Rà soát code và bảo mật

Đối chiếu frontend với controller: method PATCH danh mục, cấu trúc phân trang `hasNext`, thuộc tính snapshot, đường dẫn thống kê và phương thức API client. TypeScript build kiểm tra toàn bộ import/types. Rà soát các luồng ghi có transaction và khóa lịch, SQL dùng bind parameters, quyền sở hữu kiểm tra ở server, role đăng ký cố định, trạng thái tài khoản đọc lại mỗi request, lỗi không lộ SQL/mật khẩu, session HttpOnly và CSRF không tắt.


## Phần chưa xác nhận


Chưa đo tải, quét dependency Java/container, kiểm thử trình duyệt tự động đầy đủ, mô phỏng nhiều instance hoặc triển khai HTTPS. FE unit test và kiểm tra HTTP không thay thế kiểm thử toàn bộ UI. Kết quả audit NPM không chứng minh ứng dụng không có lỗ hổng. Tên image Docker dùng major/stable tags, chưa pin digest; cần pin digest và kiểm tra image trước triển khai nghiêm túc.

## Đối chiếu khi chuyển database

BE dùng chung project Supabase và database postgres với SportHub. Đã kết nối PostgreSQL 17.11 qua pooler cổng 5432 và TLS. Trước khi chạy Flyway, schema garage_booking chưa tồn tại. Sau khi backend khởi động, schema có 11 bảng nghiệp vụ và bảng flyway_schema_history; migration phiên bản 1 thành công. Kiểm tra chỉ đọc thấy schema sporthub vẫn tồn tại và bảng garage_booking.app_user trống. Seed đã tắt.

Backend kết nối DB chung trả 200 UP tại actuator health, cấp CSRF trả 200, đọc danh sách lịch khi chưa đăng nhập trả 401. Các kiểm thử tạo dữ liệu và ảnh demo ở phần trước dùng H2. Maven verify sau chuyển đổi thành công, 15 ca H2 ở chế độ PostgreSQL đạt, 15 ca PostgresBookingIntegrationTest bị bỏ qua vì máy thiếu Docker. Compose hai service đã được kiểm tra cấu trúc YAML; build và chạy container cùng Nginx chưa xác nhận.
