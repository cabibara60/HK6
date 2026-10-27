# SportHub — Đặt sân thể thao và thuê dụng cụ

Trạng thái: đã chốt đề tài; phạm vi và kiến trúc bên dưới là đề xuất để thống nhất trước khi lập kế hoạch triển khai.

## 1. Quyết định đã thống nhất

- Đề tài: quản lý đặt sân thể thao kết hợp thuê dụng cụ.
- Hình thức thực hiện: bài làm cá nhân, một người phát triển toàn bộ frontend, backend, database và tài liệu.
- Backend Java, cơ sở dữ liệu PostgreSQL; có frontend và đóng gói Docker để chạy trên máy khác.
- Theo yêu cầu mới nhất của người dùng: để tích hợp cổng thanh toán/VNPay sang giai đoạn sau. Không cần tìm hoặc đọc source cổng thanh toán ở bước này.
- Hiện chỉ có tài liệu đề xuất, chưa tạo ứng dụng hay cấu hình triển khai.

## 2. Mục tiêu và giới hạn

Xây dựng hệ thống cho một cơ sở thể thao có nhiều sân. Khách xem lịch, đặt sân, chọn dụng cụ đi kèm; quản trị viên kiêm chủ sân nhận khách, giao dụng cụ, nhận trả, thu tiền và quản lý dữ liệu. Bản đầu chỉ có hai vai trò, không xây màn hình và phân quyền nhân viên riêng.

Để phù hợp bài cá nhân, đề xuất bắt đầu bằng một cơ sở cầu lông với 2–4 sân và vợt cho thuê theo số lượng. Mỗi đơn gồm một sân, một khung giờ 60 phút và các dòng thuê dụng cụ. Đây là phạm vi đề xuất mới, chưa phải yêu cầu đã được người dùng xác nhận. Bóng đá mini, nhiều khung giờ liên tiếp và nhiều cơ sở có thể bổ sung sau nếu còn thời gian.

Chưa đưa vào bản đầu: thanh toán trực tuyến, tự động hoàn tiền, ví tiền, giải đấu, ghép đội, chat, ứng dụng di động riêng và chương trình tích điểm.

## 3. Vai trò

| Vai trò | Chức năng |
|---|---|
| Khách hàng | Đăng ký/đăng nhập, xem sân và lịch, đặt sân, chọn dụng cụ, xem/hủy đơn theo quy định |
| Quản trị viên / chủ sân | Xem lịch vận hành, nhận khách, giao/nhận dụng cụ, xác nhận thu tiền; quản lý sân, dụng cụ, giá, lịch đóng sân và xem thống kê |

Phân quyền phải kiểm tra ở backend. Khách chỉ được thao tác trên đơn của mình. Quyền không chỉ được thể hiện bằng việc ẩn nút trên giao diện.

## 4. Chức năng bản đầu

1. Tài khoản và phân quyền hai vai trò: khách hàng và quản trị viên.
2. Danh sách sân có ảnh, giá theo giờ và trang chi tiết; ban đầu chỉ có một môn thể thao.
3. Lịch theo ngày; xem giờ trống, giờ đã đặt và giờ đóng sân.
4. Mỗi đơn đặt một khung giờ 60 phút; kiểm tra lại tình trạng tại thời điểm ghi đơn.
5. Thuê dụng cụ theo số lượng trong cùng khoảng thời gian đặt sân.
6. Quản lý vòng đời đơn, nhận khách, giao dụng cụ và hoàn thành đơn.
7. Thu tiền tại quầy, lưu số tiền đã thu và người xác nhận; giao diện ghi rõ phương thức này.
8. Quản lý sân, dụng cụ, giá cố định theo giờ của từng sân và lịch đóng sân.
9. Thống kê cơ bản: số đơn theo trạng thái, tiền đã thu và dụng cụ chưa trả; chưa cần biểu đồ hoặc tính công suất sân.

Giá phải do backend tính. Đơn lưu lại giá từng khung giờ và từng dòng thuê tại thời điểm đặt, để thay đổi bảng giá không sửa lịch sử đơn cũ. Tiền dùng BigDecimal/NUMERIC; không dùng float/double cho phép tính tiền.

Nhóm giao diện dự kiến: tài khoản; danh sách sân và lịch; đặt sân và đơn của tôi; lịch vận hành của chủ sân; quản lý sân/dụng cụ; thống kê cơ bản. Ưu tiên làm thông suốt một đơn từ đặt đến trả trước khi mở rộng giao diện.

## 5. Quy tắc nghiệp vụ cốt lõi

### Đặt sân

- Khung giờ được hiểu là khoảng [bắt đầu, kết thúc): đơn kết thúc lúc 18:00 có thể liền với đơn bắt đầu lúc 18:00.
- Không đặt giờ đã qua hoặc ngoài giờ mở cửa.
- Một sân không có hai đơn đang chiếm chỗ trùng thời gian.
- Đơn tạo thành công được xác nhận ngay khi còn chỗ. Bản đầu không giữ chỗ chờ thanh toán trực tuyến.
- Trước mắt đề xuất cho khách hủy trước giờ bắt đầu ít nhất hai tiếng, khi chưa nhận sân và chưa thu tiền. Đây là quy tắc giả định cần chốt, không phải quy định hiện có của cơ sở.
- Đơn đã thu tiền không hủy trong bản đầu; nếu sau này hỗ trợ, phải có quy trình hoàn tiền rõ ràng. Không tạo nút hủy dẫn tới tình trạng tiền và đơn không khớp.
- Chỉ tạo lịch đóng sân ở khoảng chưa có đơn đang chiếm chỗ; kiểm tra trong cùng transaction với thao tác ghi lịch.

### Thuê dụng cụ

- Bản đầu dùng vợt cầu lông làm dụng cụ demo, quản lý theo loại và số lượng; chưa quản lý serial từng món hoặc bán vật tư tiêu hao.
- Số lượng thuê phải là số nguyên dương.
- Tồn có thể cho thuê bằng tổng sử dụng được trừ lượng đã phân bổ cho các đơn giao nhau về thời gian.
- Tạo đơn phải giữ được cả sân lẫn dụng cụ hoặc không tạo gì; không để lại đơn thiếu một phần.
- Đơn theo dõi riêng số lượng đã giao và đã nhận trả. Chỉ hoàn thành khi đã xử lý đủ dụng cụ và thanh toán.
- Để giảm phạm vi, giao và nhận trả toàn bộ số lượng của đơn trong một lần; chưa hỗ trợ trả từng phần hay tính phí mất/hỏng tự động.
- Dụng cụ hỏng hoặc chưa được trả phải ảnh hưởng đến khả năng giao thực tế. Đặt chỗ cho tương lai không đồng nghĩa dụng cụ đã nằm ở quầy.

### Thanh toán tại quầy

- Quản trị viên xác nhận đã thu đủ số tiền phải trả; bản đầu chưa hỗ trợ chia nhiều đợt.
- Không cho xác nhận thu trùng khi thao tác bị gửi lại.
- Doanh thu đã thu và giá trị đơn đặt là hai chỉ số khác nhau.
- Không mô tả thanh toán tại quầy là đã tích hợp VNPay.

## 6. Trạng thái đề xuất

Vòng đời đơn: CONFIRMED -> CHECKED_IN -> COMPLETED; CONFIRMED -> CANCELLED nếu đáp ứng điều kiện.

Thanh toán: UNPAID -> PAID, lưu riêng với trạng thái sử dụng sân.

Dụng cụ: lưu số lượng đặt, giao và trả trên từng dòng; không suy diễn đã trả từ việc kết thúc giờ đặt.

Không dùng chung một cột trạng thái để diễn tả đồng thời đặt sân, thu tiền và trả dụng cụ. Không cho sửa trạng thái tùy ý qua API chung.

## 7. Kiến trúc và công nghệ đề xuất

- Frontend: React + TypeScript; thư viện giao diện cụ thể quyết định sau.
- Backend: Java 21 + phiên bản Spring Boot tương thích, Spring Security, Spring Data JPA.
- Database: PostgreSQL, quản lý migration bằng Flyway.
- Cấu trúc một backend, chia module theo nghiệp vụ: identity, venue, booking, rental, payment, reporting.
- REST API; DTO riêng cho yêu cầu/phản hồi, không trả trực tiếp entity JPA.
- Đề xuất xác thực bằng session với cookie HttpOnly khi giao diện và API cùng origin.
- Docker Compose dự kiến gồm frontend/reverse proxy, backend và PostgreSQL; named volume cho dữ liệu, healthcheck và cấu hình qua biến môi trường.

Chưa dùng microservices hoặc hàng đợi trong bản đầu. Khi có source thanh toán, mới đánh giá tích hợp thư viện, module nội bộ hay gọi API dịch vụ có sẵn.

## 8. Thiết kế OOP dự kiến

| Thành phần | Trách nhiệm |
|---|---|
| Booking | Bảo vệ điều kiện nhận sân, hủy đơn và hoàn thành đơn |
| BookingService | Điều phối transaction, kiểm tra quyền, giữ sân và phân bổ dụng cụ |
| PricingService | Tính giá sân và thuê dụng cụ, tạo bản chụp giá cho đơn; chưa cần nhiều chiến lược giá |
| Booking.cancel() | Bảo vệ điều kiện hủy đã chốt; chưa tách interface khi chỉ có một chính sách |
| RentalAllocation | Theo dõi số lượng đặt/giao/trả và tính hợp lệ của các thay đổi |
| PaymentService | Ghi nhận thu tiền và bảo vệ tính duy nhất của việc xác nhận |

Ưu tiên kết hợp đối tượng và interface có hành vi thực. Không tạo lớp con người dùng chỉ để biểu diễn vai trò. Nếu rubric yêu cầu kế thừa lớp hoặc đa hình cụ thể, chọn một quan hệ có hành vi chung thực sự và giải thích được sau khi xem rubric; không tự tạo cây kế thừa chỉ để đủ hình thức. Giá giờ cao điểm và PricingPolicy nhiều cách tính là phần mở rộng, không bắt buộc trong bản đầu.

## 9. Dữ liệu dự kiến

Các nhóm chính: users, courts, court_closures, bookings, equipment_types, rental_allocations và payment_records. Mỗi booking lưu trực tiếp thời gian bắt đầu/kết thúc cho một khung giờ; một trường role trong users đủ cho hai vai trò. Danh mục môn thể thao, bảng quy tắc giá, bảng nhiều khung giờ và lịch sử sự kiện chi tiết chỉ bổ sung khi có use case cần thiết.

Đây là danh sách định hướng, chưa phải schema được duyệt. Các chỉ mục, khóa ngoại và cách biểu diễn khung giờ sẽ được chốt cùng thiết kế chi tiết. Không thêm bảng nếu không phục vụ use case.

Để chống đặt trùng, đề xuất khóa bản ghi sân bằng transaction trước khi kiểm tra và ghi đơn; mọi đường ghi lịch phải theo cùng quy ước. Với dụng cụ dùng chung, khóa các loại dụng cụ theo thứ tự cố định rồi kiểm tra tổng lượng đặt giao nhau. Có thể bổ sung ràng buộc cơ sở dữ liệu phù hợp sau khi chốt schema. Chỉ kiểm tra ở giao diện là không đủ.

## 10. Kịch bản demo và tiêu chí nghiệm thu

1. Khách chọn sân lúc 18:00–19:00, thuê hai vợt và xem tổng tiền do backend tính.
2. Hai khách đồng thời đặt cùng sân/giờ; chỉ một đơn được tạo thành công.
3. Hai đơn khác sân cùng thuê lượng dụng cụ cuối; tổng phân bổ không vượt tồn sử dụng được.
4. Quản trị viên nhận khách, ghi nhận giao dụng cụ, xác nhận thu tiền và nhận trả.
5. Hủy đơn hợp lệ giải phóng lịch và lượng dụng cụ chưa giao.
6. Đổi bảng giá không đổi tiền của đơn đã đặt.
7. Khách không thể sửa đơn của người khác hoặc gọi chức năng quản trị viên.
8. Dashboard khớp dữ liệu demo, phân biệt tiền đã thu với đơn chưa thu.
9. Máy khác có Docker chạy được theo README, migration và seed tạo đủ tài khoản demo.

Các trường hợp cạnh tranh, quyền sở hữu đơn, giá lưu lịch sử và ghi nhận thu tiền lặp là ứng viên kiểm thử quan trọng. Hiện chưa có ứng dụng, chưa chạy test và chưa xác minh Docker.

## 11. Tài liệu bàn giao dự kiến

README chạy dự án, tài khoản demo, use case, class diagram, ERD, sequence đặt sân, sequence nhận/trả dụng cụ và mô tả chính sách giá/hủy. Bài cá nhân không cần bảng phân công nhóm.

Thứ tự triển khai dự kiến: chốt nghiệp vụ và dữ liệu; hoàn thành một luồng đặt sân xuyên suốt; bổ sung thuê/trả dụng cụ và thu tiền; hoàn thiện quản trị và thống kê; đóng gói Docker và chuẩn bị báo cáo/demo. Đây là thứ tự ưu tiên, chưa phải lịch theo tuần vì chưa biết hạn nộp.

## 12. Thông tin còn cần trước khi lập kế hoạch triển khai

- Hạn nộp và thời gian có thể dành mỗi tuần; hình thức cá nhân đã được xác nhận, không cần hỏi lại số thành viên.
- Rubric hoặc yêu cầu bắt buộc của giảng viên, nhất là Java thuần/framework và kế thừa lớp.
- Xác nhận đề xuất thu gọn: một cơ sở cầu lông, hai vai trò, một khung giờ 60 phút mỗi đơn và thu tiền tại quầy.
- Duyệt phạm vi bản đầu; cổng thanh toán giữ ở giai đoạn sau theo quyết định hiện tại.
