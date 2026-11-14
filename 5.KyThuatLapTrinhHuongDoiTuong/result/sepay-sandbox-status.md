# Kết quả tích hợp SePay — 11/11/2026

Đã triển khai bản nhận IPN mới và kiểm tra trên demo công khai.

## Endpoint và xác thực

`POST https://sporthub.ducanhdev2k.dpdns.org/api/sepay/ipn`

Header webhook ngân hàng theo cấu hình SePay:

```http
Authorization: Apikey <giá trị sepay.ipn-secret>
Content-Type: application/json
```

Endpoint chỉ nhận khóa trong `Authorization: Apikey ...` và đối chiếu với `sepay.ipn-secret` ở backend. Cấu hình API Key trong SePay dùng chính giá trị khóa này. Yêu cầu chỉ có `X-Secret-Key` trả HTTP 401.

## Kết quả xử lý

- Webhook ngân hàng nhận các trường `id`, `code`, `transferType`, `transferAmount`.
- `code` được đối chiếu với `payment_records.invoice`, tương ứng `order_invoice_number` do API checkout tạo. Mã đặt sân dạng `SH-...` là trường riêng.
- Giao dịch tiền vào khớp hóa đơn và đúng số tiền được ghi nhận khi đơn đã nhận sân.
- Mã chưa tồn tại và giao dịch tiền ra được phản hồi HTTP 200 với `success: true, processed: false`.
- Giao dịch đã xử lý được gửi lại với cùng ID trả `processed: true`, giữ một bản ghi thanh toán.
- Một ID giao dịch khác cho hóa đơn đã thanh toán trả HTTP 409 để đối soát.
- ID ngân hàng được lưu dạng `bank:<id>` để phân biệt với ID giao dịch của Cổng thanh toán.

## Kiểm tra trên bản đã triển khai

| Ca thử | HTTP | Kết quả |
|---|---|---|
| JSON nguyên mẫu của người dùng, khóa đúng | 200 | `success: true, processed: false` vì `sport6946411` chưa khớp hóa đơn |
| Thiếu header xác thực | 401 | `INVALID_IPN_KEY` |
| API key sai | 401 | `INVALID_IPN_KEY` |
| Chỉ gửi `X-Secret-Key`, đúng khóa | 401 | `INVALID_IPN_KEY` |
| IPN Checkout hợp lệ với `Authorization: Apikey` | 200 | `processed: true` |
| Authorization sai, X-Secret-Key đúng | 401 | `INVALID_IPN_KEY` |
| Authorization chứa khóa nhưng thiếu tiền tố Apikey | 401 | `INVALID_IPN_KEY` |
| Authorization dùng tiền tố Bearer | 401 | `INVALID_IPN_KEY` |
| Giao dịch tiền ra | 200 | `processed: false` |
| Hóa đơn tồn tại nhưng sai số tiền | 400 | `INVALID_REQUEST` |
| ID ngân hàng không hợp lệ | 400 | `INVALID_REQUEST` |
| Webhook ngân hàng khớp hóa đơn đơn #7 | 200 | Chuyển thanh toán sang `PAID` |
| Gửi lặp webhook của đơn #7 | 200 | Một bản ghi, giữ nguyên giao dịch |
| ID khác cho hóa đơn đã thanh toán | 409 | `PAYMENT_CONFLICT` |

## Hai giao dịch kiểm chứng

### Đơn #6 — SePay Checkout sandbox

- Lần chạy qua trang SePay bên dưới diễn ra trước khi giới hạn header chỉ còn Authorization. Bản mới đã được kiểm tra bằng cách gửi lại payload đã xác nhận với Authorization.
- Sân cầu lông, 120.000 VND.
- Mở Checkout từ nút thanh toán của SportHub và bấm giả lập thanh toán trên SePay.
- SePay quay về trang đơn thành công. Backend nhận IPN và giao diện hiển thị Đã thanh toán.
- Invoice `e05ca2f3287c4270935b5edf9ff47335`.
- Transaction `6af3e456627ae`.
- Ghi nhận lúc 10:43:23 ngày 11/11/2026, giờ Việt Nam.
- Gửi lại IPN giữ một bản ghi và giữ nguyên thời điểm thu tiền.
- Để thử trong cửa sổ nhận sân, riêng đơn thử này được chuyển từ 11:00–12:00 sang 10:00–11:00 bằng giao dịch DB có kiểm tra chủ đơn, trạng thái, thanh toán và trùng lịch.

### Đơn #7 — kiểm thử webhook ngân hàng bằng payload mô phỏng

- Sân Pickleball, 200.000 VND, 11:00–12:00 ngày 11/11/2026.
- Tạo đơn, nhận sân và tạo invoice qua API của ứng dụng.
- Gửi payload mô phỏng có mã invoice và số tiền khớp.
- Invoice `91c3ff4d83774ff18e4f55f5bfb1dc05`.
- Transaction `bank:1794369290397`.
- Ghi nhận lúc 10:54:50 ngày 11/11/2026, giờ Việt Nam.
- Sau hai lần gửi cùng payload, DB có đúng một bản ghi thanh toán.

Cả hai đơn thử đã được hoàn tất bằng API admin để giải phóng sân. Trạng thái cuối cùng là `COMPLETED` và `PAID`. Admin được đăng nhập bằng thông tin cập nhật trong `TAI_KHOAN_DANG_NHAP.txt`.

## Build và triển khai

- `npm run build` thành công.
- `gradlew.bat compileJava` và `gradlew.bat bootJar -PwithFrontend` thành công với JDK 21.
- Đóng gói JAR vào image runtime dùng Java 21 và chạy lại container Compose.
- Kiểm tra diff của ba file Java được sửa không phát hiện lỗi khoảng trắng.
- Đã sửa các đường dẫn frontend để mở trực tiếp `/login`, `/register`, `/bookings`, `/bookings/{id}`, `/admin`, `/admin/catalog`, `/admin/closures`. Các URL trả HTTP 200 và trang React.

Payload nguyên mẫu nằm trong `sepay-bank-webhook-example.json`. Mẫu IPN Checkout của giao dịch đã xác nhận nằm trong `sepay-ipn-booking-6.json`.

Tài liệu đối chiếu:
- https://docs.sepay.vn/tich-hop-webhooks.html
- https://developer.sepay.vn/vi/cong-thanh-toan/IPN
