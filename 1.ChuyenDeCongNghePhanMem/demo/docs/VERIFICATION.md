# Kết quả kiểm chứng demo

Ngày kiểm tra: **29/10/2026**. Phạm vi: ứng dụng web chạy trên trình duyệt máy tính, Java và PostgreSQL trên máy cá nhân.

## Build và chạy

- Build Java bằng JDK 21: thành công.
- Build giao diện Vite 7.3.7: thành công.
- Build Docker trực tiếp từ mã nguồn Java và Node.js: thành công.
- `docker compose up -d --wait app`: cả `app` và `db` có trạng thái **healthy**.
- Runtime container: Temurin 21.0.12.1 và PostgreSQL 17.11.
- Kiểm tra `npm audit --audit-level=low` với lockfile hiện tại: **0 cảnh báo** tại thời điểm kiểm tra.

## Kiểm tra nghiệp vụ

Đã thực hiện **28 kiểm tra HTTP** trên bản Docker bàn giao; tất cả đạt. Các nhóm tình huống chính:

| Tình huống | Kết quả quan sát |
| --- | --- |
| Đọc danh sách phòng | Chỉ trả A101, A102, B201 đang hoạt động |
| Đặt hợp lệ | HTTP 201, trả UUID của phiếu, lưu tại PostgreSQL |
| Trùng hoàn toàn, giao một phần, bị bao hoặc bao lịch cũ | HTTP 409, không tạo phiếu mới |
| Hai lượt tiếp giáp ở đầu hoặc cuối | HTTP 201 khi các điều kiện khác hợp lệ |
| Cùng giờ, khác phòng | HTTP 201 nếu phòng mới chưa có lịch trùng |
| Số người bằng 0, số thập phân hoặc vượt sức chứa | HTTP 400 |
| Giờ quá khứ, kết thúc trước/bằng bắt đầu | HTTP 400 |
| Thiếu phòng, sai UUID, thiếu múi giờ, mục đích rỗng/quá dài | HTTP 400 |
| Phòng dừng hoạt động hoặc không tồn tại | HTTP 409 hoặc 404 theo hợp đồng |
| Hai thời điểm tương đương viết bằng UTC và UTC+07:00 | Nhận diện trùng lịch và trả 409 |
| Hai yêu cầu trùng gửi đồng thời | Một HTTP 201, một HTTP 409; chỉ một phiếu mới |
| Client gửi requesterId tùy ý | Người đặt vẫn là hồ sơ do máy chủ chọn; đã đối chiếu khóa ngoại trong SQL |
| Đọc lịch theo ngày Việt Nam | Trả đúng các lịch đã ghi nhận |

Sáu phiếu tạo bởi lượt kiểm tra HTTP đã được đọc lại trong PostgreSQL rồi dọn bằng đúng UUID của chúng. Các phiếu tạo khi thao tác demo trên trình duyệt được giữ lại. Phòng A101 được để trống ở khung giờ mặc định cho bước trình diễn đầu tiên.

Kiểm tra riêng việc PostgreSQL tạm dừng: API trả **503 / BOOKING_UNAVAILABLE**; sau đó cơ sở dữ liệu được khởi động lại. Kiểm tra persistence: phiếu tạo bằng trình duyệt vẫn còn sau khi thay tiến trình Java trên host bằng ứng dụng trong Docker.

## Giao diện thật

Đã thao tác chọn phòng, nhập mục đích và bấm nút Đặt phòng bằng trình duyệt. Luồng thành công cập nhật lịch; gửi lại cùng khoảng thời gian hiển thị thông báo trùng lịch và giữ nội dung biểu mẫu.

Các hình dưới đây là **ảnh chụp ứng dụng đã chạy**, không phải hình thiết kế minh họa trong báo cáo trước.

### Giao diện đặt phòng

![Giao diện đang chạy](01-giao-dien.png)

### Ghi nhận thành công

![Đặt phòng thành công](02-thanh-cong.png)

### Từ chối trùng lịch

![Thông báo trùng lịch](03-trung-lich.png)

## Đối chiếu phạm vi

Giữ một chức năng Đặt phòng học. Danh sách phòng, hồ sơ mẫu và lịch đọc theo ngày phục vụ thao tác đặt phòng. Người dùng mẫu được xác định ở máy chủ. Không bổ sung quản trị, phê duyệt hay hủy lịch. Các file báo cáo Word trước đó được giữ nguyên; ảnh thật nằm riêng tại thư mục này để dùng khi cập nhật báo cáo sau.
