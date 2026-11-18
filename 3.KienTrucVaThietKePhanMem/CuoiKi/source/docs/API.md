# API v1

Prefix `/api/v1`. Dữ liệu JSON. `Instant` truyền theo ISO-8601 UTC; FE hiển thị giờ Việt Nam. ID là số; tiền VNĐ do server lấy từ danh mục, không nhận đơn giá từ FE.

## Phiên và CSRF

1. `GET /auth/csrf` để nhận `token` và cookie phiên.
2. Với `POST`, `PATCH`, `PUT`, `DELETE`: gửi cookie kèm header `X-CSRF-TOKEN`.
3. `POST /auth/login` với `{email,password}`. Login đổi phiên; lấy lại CSRF sau đăng nhập.
4. `GET /auth/me` trả người dùng hiện tại; `POST /auth/logout` kết thúc phiên, trả `204`.

`POST /auth/register`: `{fullName,email,phone,password}`. Vai trò luôn là CUSTOMER; payload có thuộc tính không khai báo bị từ chối. Mật khẩu được BCrypt băm, không trả về API. Session hết hạn sau 30 phút không hoạt động; cookie HttpOnly, SameSite=Lax, Secure tùy môi trường HTTPS.

## Danh mục và xe

| Method | Endpoint | Vai trò / dữ liệu |
|---|---|---|
| GET | `/services` | Đã đăng nhập; dịch vụ đang hoạt động |
| GET | `/availability?date=YYYY-MM-DD&serviceIds=1,2` | Đã đăng nhập; danh sách `{startAt,endAt}` còn khoang |
| GET, POST | `/vehicles` | CUSTOMER; tạo xe `{plate,brand,model,manufactureYear}` |
| PATCH | `/vehicles/{id}` | CUSTOMER sở hữu xe; cùng cấu trúc tạo xe |
| GET | `/staff/customers` | RECEPTIONIST/ADMIN |
| GET | `/staff/customers/{id}/vehicles` | RECEPTIONIST/ADMIN |
| GET | `/staff/technicians` | RECEPTIONIST/ADMIN |

Availability là thông tin tại thời điểm đọc, chưa giữ chỗ và chưa kiểm tra xung đột của một xe cụ thể. Server kiểm tra lại xe/khoang trong transaction khi tạo hoặc đổi lịch.

## Lịch hẹn

Tạo lịch khách: `POST /appointments`. Tạo tại lễ tân: `POST /staff/appointments`, bổ sung `customerId`. Cả hai yêu cầu header `Idempotency-Key` dài 16–64 ký tự, chỉ gồm chữ, số, dấu gạch ngang và gạch dưới.

```json
{
  "vehicleId": 1,
  "serviceIds": [1, 3],
  "startAt": "2026-11-19T02:00:00Z",
  "note": "Xe phát ra tiếng kêu khi phanh"
}
```

Ngày trong ví dụ chỉ minh họa; khi demo phải dùng ngày hợp lệ trong 30 ngày tính từ lúc chạy. Tạo mới trả `201`, replay cùng payload trả `200`; cùng khóa nhưng payload khác trả `409`.

GET danh sách/chi tiết có ba prefix theo vai trò:

- Khách: `/appointments`, `/appointments/{id}` — chỉ của mình.
- Lễ tân/quản trị: `/staff/appointments`, `/staff/appointments/{id}`.
- Kỹ thuật viên: `/technician/appointments`, `/technician/appointments/{id}` — chỉ lịch được phân công.

Danh sách nhận `date`, `status`, `page=0`, `size=20`; trả `{items,page,size,hasNext}`. Chi tiết trả `{appointment,services,history}`. Truy cập ID ngoài phạm vi nhận `404`.

| Method | Endpoint | Body |
|---|---|---|
| PATCH | `/{prefix}/{id}/reschedule` | `{startAt,expectedVersion,reason}` |
| POST | `/{prefix}/{id}/cancel` | `{expectedVersion,reason}` |
| PATCH | `/staff/appointments/{id}/assignment` | `{technicianId,expectedVersion}` |
| PATCH | `/staff/appointments/{id}/extension` | `{endAt,expectedVersion,reason}` |
| POST | `/staff/appointments/{id}/transitions` | `{status,expectedVersion,note}` |

Trong hai dòng đầu, `prefix` là `appointments` hoặc `staff/appointments`. Kỹ thuật viên gọi endpoint `transitions` để bắt đầu/ghi kết quả công việc đã được giao; BE kiểm tra quyền nghiệp vụ, không chỉ URL. Mỗi lần cập nhật thành công tăng `version` và ghi lịch sử người thực hiện.

## Quản trị

| Method | Endpoint | Body / query |
|---|---|---|
| GET, POST | `/admin/services` | Tạo `{name,description,price,durationMinutes,active}` |
| PATCH | `/admin/services/{id}` | Cùng cấu trúc tạo |
| GET | `/admin/bays` | Tất cả khoang |
| PATCH | `/admin/bays/{id}` | `{name,active}` |
| GET | `/admin/users` | Danh sách tài khoản không có password hash |
| PATCH | `/admin/users/{id}` | `{role,active}` |
| GET | `/admin/summary?from=YYYY-MM-DD&to=YYYY-MM-DD` | Theo ngày bắt đầu lịch, tối đa 365 ngày |

Thống kê trả `status`, `total`, `estimated_amount`. Đây là giá trị dịch vụ dự kiến theo trạng thái, chưa phải doanh thu đã thu tiền. Hệ thống chặn tự khóa/hạ quyền, đổi vai trò khi tài khoản còn sở hữu xe và thao tác trên tài khoản/tài nguyên còn lịch đang mở.

## Lỗi

Lỗi nghiệp vụ và validation trả `{code,message,fieldErrors,traceId}`. Lỗi từ bộ lọc bảo mật có `{code,message}`. FE hiển thị `message`; không hiển thị stack trace hoặc SQL. `X-Request-ID` hỗ trợ đối chiếu request.

- `400`: JSON, kiểu dữ liệu hoặc validation không hợp lệ.
- `401`: chưa đăng nhập / phiên hết hạn.
- `403`: sai vai trò hoặc CSRF.
- `404`: không tồn tại hoặc ngoài quyền sở hữu.
- `409`: xung đột slot, phiên bản, khóa idempotency hoặc dữ liệu duy nhất.
- `422`: vi phạm thời gian, trạng thái hoặc quy tắc nghiệp vụ.
- `429`: Nginx giới hạn tốc độ đăng nhập/đăng ký. Lớp Nginx có thể trả HTML, FE dùng thông báo lỗi chung.

Kiểm tra thực tế bằng [smoke_test.py](../scripts/smoke_test.py), không truyền mật khẩu qua query string hoặc ghi cookie phiên vào repository.
