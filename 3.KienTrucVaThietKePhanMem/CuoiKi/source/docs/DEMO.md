# Kịch bản demo cho nhóm bốn người

## Nguyễn Đức Anh — kiến trúc và nghiệp vụ chính (40%)

Chạy `docker compose up -d --build --wait` từ thư mục `source` có file `.env`. Mở `compose.yaml`, giải thích một container phục vụ React qua Nginx và chuyển `/api` cho Spring Boot nội bộ. PostgreSQL dùng chung với SportHub qua schema `garage_booking`. Giao diện mở tại `http://localhost:8089` theo mặc định. BE chia package theo chức năng; lớp service giữ transaction và quy tắc, repository truy cập JDBC. Mở migration để chỉ ra khóa slot theo khoang, xe, kỹ thuật viên.

Đăng nhập khách, dùng xe mẫu, chọn dịch vụ và một giờ trống ngày mai. Tạo lịch, mở chi tiết thấy trạng thái chờ xác nhận, giá dự kiến và lịch sử. Đổi sang giờ khác rồi hủy. Giải thích rollback khi đổi lịch sang chỗ đã kín, `Idempotency-Key` chống gửi lặp và `expectedVersion` chống ghi đè dữ liệu vừa cập nhật.

## Thành viên 2 — tài khoản và dữ liệu (20%)

Đăng ký tài khoản mới, thêm xe. Đăng nhập `customer2@garage.test` để thấy danh sách xe/lịch khác với khách thứ nhất. Mở kiểm thử IDOR và đăng ký có thuộc tính role để chứng minh server áp quyền. Giải thích session HttpOnly, CSRF và mật khẩu BCrypt.

## Thành viên 3 — giao diện React (20%)

Trình diễn trang tổng quan, màn hình đặt lịch gồm chọn xe/dịch vụ/ngày/giờ, phần tổng hợp giá và thời lượng. Thu hẹp cửa sổ để kiểm tra bố cục mobile. Thử bỏ trống trường bắt buộc hoặc chọn ngày không phù hợp; FE hiển thị thông báo từ BE. Giải thích cùng origin giúp cookie hoạt động qua Vite/Nginx.

## Thành viên 4 — điều phối, quản trị và kiểm thử (20%)

Đăng nhập lễ tân, mở lịch đang chờ → xác nhận → phân công kỹ thuật viên. Đăng nhập kỹ thuật viên để thấy công việc vừa nhận. Đăng nhập quản trị, sửa giá dịch vụ; giá snapshot trên lịch cũ giữ nguyên. Mở báo cáo theo khoảng ngày và phân biệt giá trị dự kiến với doanh thu.

Chạy `mvn verify`, `npm test`, `npm run build` và smoke test. Nếu Docker có sẵn, chạy bộ PostgreSQL Testcontainers và Docker Compose. Không trình bày các ca bị skip như đã pass.

## Chuẩn bị thời gian cho chuỗi sửa chữa

Luồng bắt đầu sửa có kiểm tra thời gian thật. Để demo trực tiếp, lễ tân tạo lịch trong khung giờ hiện tại hoặc khung kế tiếp, xác nhận và phân công: kỹ thuật viên chỉ bắt đầu trong khoảng thời gian đã giữ chỗ. Ngoài giờ gara hoặc khi lịch còn ở tương lai xa, dùng kiểm thử tích hợp có Clock cố định để giải thích luồng. Không đổi đồng hồ máy và không bỏ kiểm tra thời gian chỉ để demo.

Các tài khoản và mật khẩu demo được ghi trong README. Tỷ lệ trên là phân công dự kiến; khi nộp, nhóm thay tên, ghi phần thực sự thực hiện và cập nhật minh chứng tương ứng.
