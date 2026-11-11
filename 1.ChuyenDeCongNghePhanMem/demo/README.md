# Demo Đặt phòng học trên trình duyệt máy tính

Java 21 / Spring Boot 3.5.13 · Node.js / Vite 7.3.7 · PostgreSQL 17.

Một chức năng nghiệp vụ: **Đặt phòng học**. Có biểu mẫu, lịch phòng để đối chiếu, xác nhận thành công và thông báo trùng lịch. PostgreSQL chặn lịch giao nhau ngay cả khi hai yêu cầu được gửi đồng thời.

Ảnh chạy thật và kết quả kiểm chứng: [docs/VERIFICATION.md](docs/VERIFICATION.md).

## Chạy bằng Docker (gọn nhất)

Mở Docker Desktop, mở terminal tại thư mục `demo`, chạy:

```powershell
docker compose up --build -d
```

Đợi build lần đầu hoàn tất rồi mở **http://localhost:8080**. Không cần cài Java hoặc Node.js riêng khi dùng cách này; Docker build cả hai phần.

```powershell
docker compose logs -f app  # Xem log
docker compose stop        # Dừng, giữ nguyên dữ liệu
docker compose start       # Chạy lại
```

PostgreSQL dùng cổng localhost **54329** để tránh đụng dịch vụ đã có. Tên DB `room_booking`, tài khoản `room_demo`, mật khẩu mặc định `demo_local_only`; đây là cấu hình demo trên máy cá nhân. Có thể sao chép `.env.example` thành `.env` để thay cổng và thông tin kết nối.

## Chạy Java trực tiếp

Cần JDK 21, Maven, Node.js 22.12+ (hoặc Node.js 24) và Docker Desktop. `JAVA_HOME` trỏ tới JDK; `mvn`, `npm`, `java` có trong PATH.

```powershell
docker compose up -d db
.\build.ps1
java -jar backend/target/room-booking-demo-1.0.0.jar
```

Mở **http://localhost:8080**. Script build giao diện và chép tài nguyên vào ứng dụng Java. Nếu công cụ chưa có trong PATH, `build.ps1` nhận tham số `-JavaHome`, `-MavenCommand`, `-NpmCommand` là đường dẫn công cụ tương ứng.

Khi chỉ chỉnh giao diện: chạy Java trước, rồi mở terminal khác:

```powershell
cd frontend
npm ci
npm run dev
```

Mở **http://localhost:5173**. Vite chuyển tiếp `/api` tới Java ở cổng 8080.

## Trình diễn trong khoảng 3 phút

1. Chọn phòng **A101**, chọn ngày trong tương lai, ví dụ ngày mai 09:00–10:00; nhập 20 người và mục đích học nhóm.
2. Bấm **Đặt phòng**: thông báo thành công có UUID của phiếu; lịch bên phải xuất hiện khung giờ vừa đặt.
3. Giữ nguyên phòng, đổi thành 09:30–10:30 và gửi: hệ thống báo trùng lịch, không lưu phiếu mới.
4. Đổi thành 10:00–11:00: đặt được vì hai lượt liền nhau, không giao nhau.
5. Chọn **A102**, dùng lại 09:00–10:00: được phép nếu phòng này chưa có lịch trùng.
6. Thử số người vượt sức chứa hoặc kết thúc trước bắt đầu: biểu mẫu/API từ chối.
7. Tải lại trang: lịch vẫn còn vì dữ liệu được lưu ở PostgreSQL, không phải bộ nhớ của trình duyệt.

Chọn ngày giờ tương lai tại lúc demo. Giờ trên giao diện luôn là **UTC+07:00**, kể cả khi máy người xem dùng múi giờ khác.

## Đối chiếu báo cáo

| Thành phần | Vị trí |
| --- | --- |
| Giao diện và các trạng thái yêu cầu | `frontend/src/main.js`, `frontend/src/style.css` |
| Controller → Service → Repository | `backend/src/main/java/vn/edu/ptit/roombooking/booking` |
| Người đặt, phòng, phiếu đặt | Package `user`, `room`, `booking` |
| Ba bảng và ràng buộc không trùng lịch | `backend/src/main/resources/db/migration/V1__room_booking.sql` |
| Dữ liệu mẫu | `V2__demo_data.sql` |
| Triển khai trên một máy | `compose.yaml`, `Dockerfile` |

Hồ sơ người đặt mẫu là **Nguyễn Đức Anh**, được máy chủ chọn bằng cấu hình `demo.requester-id`. Client không chọn người đặt. Không có đăng nhập, quản trị, duyệt hay hủy lịch. Node.js dùng cho build/phát triển giao diện; ứng dụng đóng gói được phục vụ bởi Java.

Các báo cáo Word đã làm được giữ nguyên. Đây là mã demo triển khai tiếp theo thiết kế; giao diện thực tế được điều chỉnh để có thêm khung lịch đọc dữ liệu phục vụ việc đặt phòng.

## API

| Phương thức | Đường dẫn | Kết quả |
| --- | --- | --- |
| GET | `/api/profile` | Tên người đặt mẫu |
| GET | `/api/rooms` | Phòng đang hoạt động: id, code, capacity |
| GET | `/api/bookings?roomId=UUID&date=YYYY-MM-DD` | Lịch của một phòng trong ngày theo giờ Việt Nam |
| POST | `/api/bookings` | Tạo phiếu; 201 khi đã ghi nhận thành công |

Ví dụ nội dung POST (thay thời gian cho phù hợp thời điểm demo):

```json
{
  "roomId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1",
  "startsAt": "2026-11-01T09:00:00+07:00",
  "endsAt": "2026-11-01T10:00:00+07:00",
  "attendeeCount": 20,
  "purpose": "Học nhóm môn Chuyên đề Công nghệ phần mềm"
}
```

Lỗi có `code`, `message`, `fieldErrors`. Sai dữ liệu: **400**; không có phòng: **404**; phòng dừng hoạt động hoặc trùng lịch: **409**; không kết nối được dữ liệu: **503**. Lỗi mất phản hồi không được tự động gửi lại để tránh tạo yêu cầu ngoài ý muốn; người dùng đối chiếu lịch trước khi thử tiếp.

Khoảng đặt có dạng `[bắt đầu, kết thúc)`. Ràng buộc GiST/exclusion của PostgreSQL bảo vệ cả yêu cầu đồng thời. Không chỉ kiểm tra phòng trống ở Java rồi mới ghi, vì cách đó có thể bỏ lọt xung đột.

## Dữ liệu và phạm vi

Flyway tự tạo bảng và dữ liệu mẫu trong lần chạy đầu. Có A101 (30 chỗ), A102 (50 chỗ), B201 (40 chỗ); B202 dừng hoạt động nên không xuất hiện trên giao diện. Dữ liệu nằm trong volume `demo_room_data` và vẫn còn khi dừng hoặc tạo lại container.

Không dùng `docker compose down -v` nếu muốn giữ lịch đã tạo: tùy chọn `-v` xóa volume cơ sở dữ liệu của demo. Ứng dụng chỉ cấu hình cho chạy trên localhost và dùng hồ sơ mẫu, phục vụ bài thành phần.
