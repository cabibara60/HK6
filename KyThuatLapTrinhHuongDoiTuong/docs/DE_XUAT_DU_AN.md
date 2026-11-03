# SportHub — Đặt sân thể thao và thuê dụng cụ

Trạng thái: đã chốt đề tài và triển khai MVP backend/frontend. Tài liệu này giữ yêu cầu và các đề xuất gốc; hướng dẫn chạy hiện hành ở [Context](context.md), bằng chứng ở [Context](context.md).

Quyết định mới nhất 2026-11-03: bài cá nhân, giữ code đơn giản; Spring Data JPA + Gradle; backend/frontend tách source nhưng đóng gói chung bằng một Dockerfile gốc; cấu hình local trực tiếp trong application.yml và compose.yaml; gửi email/VNPay để sau. Những mô tả về Maven, .env hoặc chưa có source bên dưới là lịch sử, không thay thế trạng thái ở [context.md](context.md).

## 0. Đọc trước khi tiếp tục trên máy khác

- Cập nhật tài liệu: 2026-11-03, múi giờ Asia/Ho_Chi_Minh.
- Thiết kế code chi tiết: [THIET_KE_CODE.md](THIET_KE_CODE.md); trạng thái và hướng dẫn bàn giao: [context.md](context.md). Hiện vẫn ở giai đoạn tài liệu, chưa có ứng dụng triển khai.
- Đây là tài liệu yêu cầu và bàn giao độc lập với lịch sử chat. Không cần truy cập hội thoại cũ để hiểu dự án.
- Đường dẫn tương đối từ gốc repository: `KyThuatLapTrinhHuongDoiTuong/DE_XUAT_DU_AN.md`. Không phụ thuộc đường dẫn ổ F: của máy tác giả.
- Đọc mục 1 để biết quyết định của người dùng; mục 12 để biết câu hỏi còn mở; mục 13–19 để lập kế hoạch; mục 20 để tiếp tục công việc.
- **Đã được người dùng xác nhận:** chọn đề tài đặt sân kết hợp thuê dụng cụ; làm cá nhân; dùng Java và PostgreSQL, có frontend; để tích hợp cổng thanh toán/VNPay sang giai đoạn sau. Người dùng cũng muốn có khả năng đóng gói chạy trên máy khác.
- **Đề xuất, chưa được duyệt:** cầu lông trước, hai vai trò, khung giờ 60 phút, React/TypeScript, Java 21/Spring Boot, cách tính giá/hủy, schema và API dưới đây. Không ghi nhận các đề xuất này thành yêu cầu đã được người dùng xác nhận.
- **Mặc định để lập kế hoạch:** khi chưa có ý kiến khác, dùng các đề xuất trong tài liệu để lập kế hoạch cụ thể; đánh dấu giả định trong kế hoạch. Không cần hỏi lại đề tài, số thành viên hoặc source VNPay. Trước khi lập trình, xin người dùng duyệt một lần phạm vi/thiết kế còn là đề xuất; yêu cầu làm chi tiết tài liệu bàn giao không đồng nghĩa đã duyệt toàn bộ thiết kế. Khi đã có chấp thuận trong phiên hiện tại hoặc nhật ký bàn giao, ghi nhận và tiếp tục, không hỏi lại chỉ vì đổi máy/agent.
- **Trạng thái ứng dụng tại lần cập nhật này:** thư mục dự án mới có tài liệu này. Chưa có frontend, backend, migration, Dockerfile, Compose, test hay cấu hình CI. Không có lệnh chạy ứng dụng nào đã được kiểm chứng.
- **Kết quả bàn giao mong đợi:** một ứng dụng chạy được, tài liệu thiết kế phục vụ môn OOP, dữ liệu demo và hướng dẫn chạy trên máy khác. Điểm số còn phụ thuộc rubric; hiện chưa có rubric và chưa biết hạn nộp.
- Các quy tắc chi tiết tại mục 13–19 làm rõ phạm vi mục 2–11; nếu phát hiện mâu thuẫn, sửa tài liệu trước khi viết code thay vì tự chọn một cách hiểu.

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

Phân quyền phải kiểm tra ở backend. Khách chỉ được thao tác trên đơn của mình. Quyền không chỉ được thể hiện bằng việc ẩn nút trên giao diện. Bản đầu khách tự tạo đơn; chưa cần chức năng chủ sân tạo đơn thay khách tại quầy.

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
- Trước mắt đề xuất cho khách hủy trước giờ bắt đầu ít nhất hai tiếng (đúng 120 phút vẫn được hủy), khi chưa nhận sân và chưa thu tiền. Đây là quy tắc giả định cần chốt, không phải quy định hiện có của cơ sở.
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

- Quản trị viên xác nhận đã thu đủ số tiền phải trả sau khi đơn đã CHECKED_IN; bản đầu chưa hỗ trợ trả trước, chia nhiều đợt hoặc phương thức thanh toán trực tuyến.
- Không cho xác nhận thu trùng khi thao tác bị gửi lại.
- Doanh thu đã thu và giá trị đơn đặt là hai chỉ số khác nhau.
- Không mô tả thanh toán tại quầy là đã tích hợp VNPay.

## 6. Trạng thái đề xuất

Vòng đời đơn: CONFIRMED -> CHECKED_IN -> COMPLETED; CONFIRMED -> CANCELLED nếu đáp ứng điều kiện.

Thanh toán: UNPAID -> PAID, độc lập với trạng thái sử dụng sân. paymentStatus trong API được suy ra từ việc có payment_record hợp lệ, không lưu thêm cột trạng thái tiền trùng lặp trong bookings.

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

## 13. Mặc định nghiệp vụ đủ để lập kế hoạch

Các giá trị sau là đề xuất có thể điều chỉnh khi người dùng duyệt thiết kế; agent không được mô tả chúng là quy định của cơ sở thực tế.

| Chủ đề | Mặc định đề xuất |
|---|---|
| Môn và cơ sở | Một cơ sở cầu lông; seed 3 sân, một loại vợt với 10 chiếc sử dụng được |
| Giờ mở cửa | 06:00–22:00 mỗi ngày theo Asia/Ho_Chi_Minh; 16 khung giờ 60 phút |
| Giới hạn đặt trước | Ngày bắt đầu từ hôm nay đến hết ngày hôm nay + 30 ngày theo cơ sở; bắt đầu phải sau thời điểm hiện tại |
| Khung giờ | Bắt đầu đúng đầu giờ, kết thúc sau đúng 60 phút; ví dụ 21:00–22:00 hợp lệ |
| Tiền | VND nguyên đồng, giá dương, Java BigDecimal và SQL NUMERIC(14,0); JSON trả số tiền dạng chuỗi thập phân |
| Mã | ID nội bộ số nguyên dài; mã hiển thị bookingCode duy nhất, không dùng mã này thay kiểm tra quyền |
| Thời gian | Lưu Instant/timestamptz; API ISO 8601 có offset hoặc Z; giao diện hiển thị múi giờ cơ sở |
| Giá sân | Giá theo giờ của từng sân, chưa chia ngày lễ/giờ cao điểm |
| Giá dụng cụ | Giá thuê mỗi chiếc cho một đơn 60 phút; không có đặt cọc hoặc phí hỏng/mất tự động |
| Hủy bởi khách | Chỉ chủ đơn, CONFIRMED, chưa thu tiền, còn ít nhất 120 phút trước giờ bắt đầu |
| Hủy bởi chủ sân | CONFIRMED, chưa thu tiền, có lý do bắt buộc; cho phép sau giờ bắt đầu nếu khách không đến |
| Nhận sân | Quản trị viên thực hiện trong khoảng [bắt đầu trừ 15 phút, kết thúc); kiểm tra sân chưa có khách khác đang CHECKED_IN |
| Giao dụng cụ | Giao toàn bộ khi nhận sân, cùng transaction; không có dụng cụ thì bỏ qua kiểm tra giao |
| Nhận trả | Quản trị viên nhận toàn bộ; không trả từng phần; không hoàn thành đơn khi còn dụng cụ chưa trả |
| Thu tiền | Chỉ CHECKED_IN; ghi nhận đủ tổng tiền đã chốt; không nhập số tiền tùy ý từ frontend |
| Hoàn thành | CHECKED_IN, đã thu tiền, đã trả hết dụng cụ; có thể hoàn thành sớm nhưng không bán lại phần còn lại của khung giờ |
| Không đến | Không tự hoàn thành hoặc tự coi là đã thu tiền; chủ sân hủy đơn CONFIRMED chưa thu tiền với lý do |

Một đơn gồm đúng một sân và tối đa một dòng cho mỗi loại dụng cụ. Đơn không thuê dụng cụ vẫn hợp lệ. Không nhận email/ID chủ đơn, giá hoặc tổng tiền do client gửi để quyết định chủ sở hữu và số tiền phải thu.

Không xóa cứng dữ liệu đã có đơn tham chiếu. Ngừng nhận đặt mới bằng cờ active. Khi tắt một sân, đơn đã có vẫn được phục vụ; nếu cần hủy phải xử lý từng đơn theo quy tắc. Lịch đóng sân không được giao với đơn chưa hủy, kể cả đơn đã hoàn thành sớm nhưng vẫn trong khung giờ gốc.

Tên/giá sân và tên/giá dụng cụ trong đơn là snapshot tại thời điểm đặt. Đổi tên, giá hoặc trạng thái danh mục không làm thay đổi chi tiết lịch sử. Với dụng cụ, chỉ cho giảm tồn hoặc ngừng cho thuê khi không còn phân bổ hiệu lực và không còn món đã giao chưa trả; tăng tồn và đổi giá cho đơn mới được phép. Phân bổ còn hiệu lực khi booking chưa CANCELLED và endsAt > now, bao gồm đơn đã bắt đầu nhưng chưa nhận sân. Món đã giao chưa trả luôn chặn giảm tồn/ngừng cho thuê, kể cả khi khung giờ đã kết thúc. Ví dụ lúc 10:05, đơn CONFIRMED 10:00–11:00 vẫn phải được tính; không chỉ lọc startsAt > now. Quy tắc bảo thủ này giúp bản cá nhân không phải xây luồng xử lý thiếu hàng sau khi đã nhận đặt.

## 14. Mô hình dữ liệu đề xuất

Đây là thiết kế logic, chưa phải migration. Dùng enum dạng chuỗi và khóa ngoại; chọn tên cột nhất quán snake_case khi triển khai.

| Bảng | Trường và ràng buộc chính |
|---|---|
| users | id, full_name, email duy nhất sau chuẩn hóa lowercase/trim, password_hash, role CUSTOMER/ADMIN, active, created_at |
| courts | id, name, image_url hoặc đường dẫn ảnh tĩnh, hourly_price > 0, active, created_at |
| court_closures | id, court_id, starts_at, ends_at, reason, created_by, created_at; starts_at < ends_at |
| bookings | id, booking_code duy nhất, customer_id, court_id, court_name_snapshot, starts_at, ends_at, court_price_snapshot, rental_subtotal, total_amount, status, cancelled_reason, request_key, request_fingerprint, created_at, checked_in_at, completed_at, cancelled_at |
| equipment_types | id, name, total_quantity >= 0, rental_price > 0, active |
| rental_allocations | id, booking_id, equipment_type_id, equipment_name_snapshot, quantity > 0, unit_price_snapshot, line_total, handed_over_quantity, returned_quantity; UNIQUE(booking_id, equipment_type_id) |
| payment_records | id, booking_id duy nhất, amount, method CASH, collected_by, collected_at |

Quan hệ: một user có nhiều booking; một court có nhiều booking và closure; một booking có nhiều rental_allocation và tối đa một payment_record; mỗi rental_allocation tham chiếu một equipment_type.

Không lưu password rõ. Kiểm tra 0 <= returned_quantity <= handed_over_quantity <= quantity. Trong phạm vi giao/trả một lần, số đã giao và trả chỉ chuyển từ 0 sang quantity. Một đơn đã hủy không được có dụng cụ đã giao hoặc payment_record.

UNIQUE(customer_id, request_key) hỗ trợ gửi lại yêu cầu đặt sân an toàn. request_key là UUID client tạo cho một ý định đặt; request_fingerprint đại diện nội dung chuẩn hóa gồm sân, giờ và danh sách dụng cụ được sắp theo ID. Cùng key và cùng nội dung trả lại đơn cũ; cùng key khác nội dung trả 409. Đơn cũ đã hủy vẫn được trả lại khi dùng lại key, không âm thầm tạo đơn mới.

Chỉ mục dự kiến: bookings(court_id, starts_at, ends_at), bookings(customer_id, created_at), bookings(status, starts_at), rental_allocations(equipment_type_id, booking_id), court_closures(court_id, starts_at, ends_at). Kiểm tra hiệu năng và ràng buộc cụ thể sau khi có migration; không thêm bảng sport_types/price_rules cho use case chưa có.

## 15. Transaction, cạnh tranh và tính toàn vẹn

Lịch khả dụng là thông tin tham khảo; kết quả tạo đơn mới là quyết định cuối cùng. Khi hai người cùng thấy một ô trống, một người có thể nhận 409 và phải tải lại lịch.

Thứ tự khóa thống nhất cho mọi thao tác ghi tài nguyên: court theo ID tăng dần, sau đó equipment_types theo ID tăng dần, sau đó booking cần sửa nếu có. Mọi luồng sửa đơn, tạo closure, thay tồn hoặc chuyển trạng thái phải theo cùng quy ước cho các tài nguyên chúng chạm tới. Nếu không cần court thì chỉ khóa equipment_types trước; không khóa booking rồi quay ngược lại khóa court hoặc equipment_types.

Tạo đơn trong một transaction:

1. Xác thực CUSTOMER, kiểm tra request_key; khóa court tương ứng.
2. Khóa các loại dụng cụ được yêu cầu theo thứ tự ID tăng dần; kiểm tra key lần nữa khi cần xử lý gửi lại đồng thời. Nếu tranh chấp UNIQUE ở bước ghi, rollback rồi đọc lại trong transaction mới, không tiếp tục dùng transaction đã lỗi.
3. Kiểm tra giờ mở cửa, giới hạn đặt trước, active, closure và đơn giao thời gian. Hai khoảng giao nhau khi existing.start < requested.end và existing.end > requested.start. Đơn CANCELLED không chiếm chỗ; các trạng thái còn lại giữ nguyên khung giờ đã đặt.
4. Với từng loại dụng cụ, cộng quantity của các phân bổ thuộc đơn chưa hủy giao thời gian; cộng thêm yêu cầu mới và so với total_quantity. Vì khung 60 phút thẳng giờ, các đơn giao cùng khung đều chiếm dụng đồng thời.
5. Tính và lưu snapshot giá, chủ đơn lấy từ session, tạo booking cùng các dòng thuê. Bất kỳ lỗi nào đều rollback toàn bộ; không để lại đơn thiếu dụng cụ.

Khả dụng theo lịch không bảo đảm món hàng đã được khách trước trả đúng giờ. Khi CHECKED_IN, đếm thực tế các món đã giao chưa trả trên tất cả đơn, kể cả đơn đã qua giờ kết thúc. Nếu tồn thực tế không đủ hoặc sân còn một đơn CHECKED_IN khác, trả 409 và giữ nguyên đơn, chưa giao món nào, chưa thu tiền. Chủ sân phải giải quyết việc trả chậm; bản đầu không tự thay dụng cụ, thu phí trễ hay hoàn tiền.

Đổi tồn, tạo closure và hủy đơn phải dùng khóa tương ứng để không chạy lọt giữa bước kiểm tra và ghi. Không gọi dịch vụ mạng ngoài trong transaction giữ khóa. Đăng ký thu tiền khóa booking, kiểm tra CHECKED_IN và UNIQUE(payment_records.booking_id); gửi lại yêu cầu trả bản ghi đã có, không tạo thêm tiền đã thu. Gửi lại check-in/return/complete trong đúng trạng thái đích trả dữ liệu hiện tại, không cộng giao/trả lần hai; chuyển từ trạng thái không phù hợp trả 409.

Không tự nhận là đã chống đặt trùng nếu mới kiểm tra bằng JavaScript, bằng truy vấn trước transaction, hoặc bằng test tuần tự. Phải có bằng chứng hai transaction thật cùng ghi vào PostgreSQL. Nếu thay giải pháp khóa bằng ràng buộc PostgreSQL khác, cập nhật tài liệu và chứng minh cả sân lẫn tồn dụng cụ.

## 16. Hợp đồng API đề xuất

Prefix `/api`. ID nội bộ và tiền được trả dạng chuỗi trong JSON để tránh mất chính xác trên frontend. Collection trả `{items, page, size, totalItems}` với page bắt đầu từ 0, size mặc định 20, tối đa 100. Ngày lọc dạng YYYY-MM-DD theo cơ sở, thời điểm dạng ISO 8601 có offset. Không trả entity JPA trực tiếp.

| Method và đường dẫn | Quyền | Nội dung chính |
|---|---|---|
| GET /auth/csrf | Public | Token CSRF cho các thao tác ghi |
| POST /auth/register | Public + CSRF | fullName, email, password; chỉ tạo CUSTOMER; không tự đăng nhập |
| POST /auth/login | Public + CSRF | email, password; tạo session, trả user hiện tại |
| GET /auth/me | Đã đăng nhập | id, fullName, email, role |
| POST /auth/logout | Đã đăng nhập + CSRF | Hủy session |
| GET /courts | Public | Danh sách sân active |
| GET /courts/{id} | Public | Chi tiết sân; không lộ dữ liệu khách |
| GET /courts/{id}/availability?date=... | Public | Các khung giờ và lượng dụng cụ còn theo lịch của từng khung; không lộ danh tính người đặt |
| GET /equipment-types | Public | Danh mục active, giá thuê, số lượng danh mục; số lượng này không thay cho khả dụng theo giờ |
| POST /bookings | CUSTOMER + CSRF | courtId, startsAt, rentalItems[{equipmentTypeId, quantity}], requestKey; backend tự tính endsAt và giá |
| GET /bookings/mine | CUSTOMER | Danh sách đơn của chính mình, mới nhất trước |
| GET /bookings/{id} | Chủ đơn hoặc ADMIN | Chi tiết đơn gồm snapshot giá, dòng thuê, paymentStatus và hành động hợp lệ |
| POST /bookings/{id}/cancel | Chủ đơn hoặc ADMIN + CSRF | reason; áp dụng điều kiện tương ứng, không sửa tùy ý status |
| GET /admin/bookings?date=...&status=... | ADMIN | Lọc lịch theo ngày bắt đầu; mặc định hôm nay tại cơ sở, thứ tự giờ bắt đầu rồi ID |
| POST /admin/bookings/{id}/check-in | ADMIN + CSRF | Nhận sân và giao toàn bộ dụng cụ trong một transaction |
| POST /admin/bookings/{id}/return-equipment | ADMIN + CSRF | Nhận trả toàn bộ dụng cụ đã giao; đơn không thuê thì thao tác không làm gì |
| POST /admin/bookings/{id}/collect-cash | ADMIN + CSRF | Ghi nhận đúng totalAmount đã lưu; không nhận amount tùy ý |
| POST /admin/bookings/{id}/complete | ADMIN + CSRF | Kiểm tra đủ điều kiện rồi kết thúc đơn |
| GET /admin/courts | ADMIN | Cả sân active/inactive |
| POST /admin/courts; PATCH /admin/courts/{id} | ADMIN + CSRF | Tên, ảnh tĩnh, giá dương, trạng thái active |
| GET /admin/court-closures?courtId=...&date=... | ADMIN | Các khoảng đóng sân giao với ngày được lọc |
| POST /admin/court-closures | ADMIN + CSRF | courtId, startsAt, endsAt, reason; kiểm tra trùng đơn |
| DELETE /admin/court-closures/{id} | ADMIN + CSRF | Gỡ một lịch đóng; không xóa đơn |
| GET /admin/equipment-types | ADMIN | Cả danh mục active/inactive |
| POST /admin/equipment-types; PATCH /admin/equipment-types/{id} | ADMIN + CSRF | Tên, giá, tồn, active; tuân thủ điều kiện đổi tồn |
| GET /admin/summary?date=... | ADMIN | Số đơn theo trạng thái của ngày bắt đầu; tiền thu trong ngày collectedAt; tổng dụng cụ đã giao chưa trả tại thời điểm xem |

Booking detail tối thiểu: id, bookingCode, courtId, courtName, startsAt, endsAt, status, courtAmount, rentalAmount, totalAmount, paymentStatus, rentalItems và availableActions. availableActions để hỗ trợ UI; backend vẫn kiểm tra lại mọi hành động.

Lỗi trả `{code, message, fieldErrors, requestId}`; message có thể hiển thị cho người dùng, không chứa stacktrace hoặc câu SQL. Mã HTTP: 400 dữ liệu sai, 401 chưa đăng nhập, 403 sai vai trò/CSRF, 404 không tồn tại hoặc khách truy cập đơn của người khác, 409 xung đột nghiệp vụ. Một số code ổn định: VALIDATION_ERROR, SLOT_UNAVAILABLE, EQUIPMENT_UNAVAILABLE, RESOURCE_NOT_RETURNED, INVALID_BOOKING_STATE, CANCELLATION_NOT_ALLOWED, IDEMPOTENCY_CONFLICT.

POST tạo mới trả 201; gửi lại cùng requestKey/nội dung trả 200 với đơn cũ. Các action khác trả 200 với booking detail mới, trừ logout trả 204. Email trùng trả 409. Giới hạn đăng ký đề xuất: fullName 2–100 ký tự, email tối đa 254 ký tự và hợp lệ, password 8–72 ký tự; không cho client gửi role để nâng quyền.

Không có endpoint sửa status chung hoặc DELETE booking. Gỡ closure lặp trả 404 nếu đã không còn; đọc thông tin public không bao giờ trả email người đặt sân.

## 17. Cấu trúc mã, bảo mật và giao diện

Cấu trúc repository dự kiến, chưa được tạo:

```text
KyThuatLapTrinhHuongDoiTuong/
  DE_XUAT_DU_AN.md
  README.md
  compose.yaml
  .env.example
  backend/
    pom.xml, mvnw, mvnw.cmd
    src/main/java/.../{identity,venue,booking,rental,payment,reporting}/
    src/main/resources/db/migration/
    src/test/
  frontend/
    package.json, package-lock.json
    src/{features,components,lib}/
  docs/
    implementation-plan.md
    verification.md
```

Package Java gốc do agent chọn và ghi vào README; một backend dạng modular monolith, không tạo sáu ứng dụng. Trong mỗi module, chia controller/service/domain/repository khi cần; không tạo lớp trung gian chỉ để chuyển tham số. Booking chứa kiểm tra trạng thái; service điều phối quyền, khóa và transaction; repository không được gọi từ frontend/controller để bỏ qua nghiệp vụ.

React + TypeScript là đề xuất mặc định, không phải yêu cầu framework đã được người dùng xác nhận. Agent chọn thư viện UI vừa đủ và khóa phiên bản trong lockfile. Ảnh sân dùng asset tĩnh đóng gói kèm frontend; chưa có upload file hoặc lưu trữ đám mây. Giao diện tiếng Việt, hiển thị tiền VND và thời gian địa phương rõ ràng; ưu tiên lịch ngày, trạng thái ô giờ, tổng tiền và thông báo xung đột dễ hiểu.

Sáu nhóm màn hình: tài khoản; sân/lịch khả dụng; đặt sân/đơn của tôi/chi tiết; lịch vận hành chủ sân; quản lý sân/dụng cụ/đóng sân; thống kê. Có trạng thái đang tải, trống, lỗi và xác nhận trước khi hủy/thu tiền. Khi nhận 409 lúc đặt, giữ lựa chọn để khách sửa, tải lại khả dụng và không hiển thị đặt thành công.

Đề xuất session qua cookie HttpOnly, CSRF token cho tất cả request ghi kể cả đăng nhập/đăng ký, cùng origin khi chạy Compose. Frontend lấy lại token sau đăng nhập/đăng xuất khi cần. Local development dùng proxy `/api` thay vì mở CORS tùy ý. Secure cookie cấu hình theo HTTPS; tài liệu local HTTP phải mô tả ngoại lệ development. Hash password bằng bộ mã hóa phù hợp của Spring Security, không tự viết thuật toán hoặc lưu mật khẩu rõ.

Không trả password_hash, không ghi mật khẩu/cookie/session/secret vào log, không commit `.env`. CUSTOMER không được tạo ADMIN. ADMIN demo được tạo qua seed development với mật khẩu lấy từ biến môi trường; cấu hình thiếu thì hướng dẫn người chạy bổ sung thay vì âm thầm dùng mật khẩu production mặc định.

Rubric OOP chưa có: không tuyên bố đã đáp ứng yêu cầu kế thừa/đa hình chỉ vì dùng Spring/JPA. Trước khi chốt class diagram, đối chiếu rubric; nếu cần nhiều chính sách giá, mở rộng PricingPolicy với hành vi khác nhau và có use case thật. Chưa tạo hệ thống plugin thanh toán khi VNPay đang được hoãn.

## 18. Chạy trên máy khác và dữ liệu demo

Không sử dụng đường dẫn tuyệt đối trên máy tác giả trong source, Compose hay tài liệu chạy. Sau khi có ứng dụng, từ thư mục dự án, README cần hướng dẫn: cài Docker/Compose, lấy repository, sao chép `.env.example` thành `.env`, điền cấu hình development, chạy `docker compose up --build`, mở địa chỉ giao diện và đăng nhập tài khoản seed. Lệnh trên hiện là mục tiêu, chưa chạy được ở trạng thái chỉ có tài liệu.

Compose dự kiến: frontend phục vụ file build và proxy `/api`, backend, postgres. Cổng giao diện host mặc định 8080, có biến APP_PORT để đổi; backend và DB dùng mạng nội bộ Compose, không cần mở cổng host trong cấu hình mặc định. PostgreSQL dùng named volume. Có healthcheck và kiểm tra sẵn sàng DB; backend dùng hostname service `postgres`, không dùng localhost để gọi DB từ container.

Biến môi trường dự kiến: APP_PORT, POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD, SPRING_PROFILES_ACTIVE, DEMO_ADMIN_EMAIL, DEMO_ADMIN_PASSWORD, DEMO_CUSTOMER_PASSWORD. Seed hai CUSTOMER có email demo cố định được README ghi rõ, dùng DEMO_CUSTOMER_PASSWORD. Giá trị trong `.env.example` chỉ là mẫu development, không có secret thực. Không thêm biến VNPay cho bản đầu.

Java 21 là mức nền đề xuất; khi triển khai chọn phiên bản Spring Boot/JDK/dependency tương thích từ tài liệu chính thức và khóa version cụ thể. Maven Wrapper và npm lockfile phải được commit. Chọn phiên bản PostgreSQL cụ thể được kiểm tra, không dùng tag latest để mô tả một môi trường tái lập.

Flyway quản lý schema. Không dùng Hibernate ddl-auto=update làm cơ chế migration bàn giao; ưu tiên validate sau migration. Seed chỉ bật trong profile development/demo và phải chạy lại không nhân đôi user/sân/dụng cụ. Seed gồm một ADMIN, hai CUSTOMER, ba sân, một loại vợt; mật khẩu tài khoản demo lấy từ cấu hình được README mô tả. Không tự đặt trước các ngày cố định đã quá khứ; dữ liệu booking demo nếu có phải tính theo ngày cơ sở và không làm reset dữ liệu mỗi lần khởi động.

Khởi động lại phải giữ dữ liệu. Dừng bằng Compose thông thường không xóa volume. Nếu README có bước reset dữ liệu demo, tách riêng, nói rõ mất dữ liệu và không đưa vào lệnh chạy mặc định. Lần nghiệm thu cuối cần dùng clone sạch và volume DB mới để chứng minh migration/seed không phụ thuộc môi trường máy tác giả.

## 19. Tiêu chí nghiệm thu và bằng chứng cần lưu

Mỗi mã dưới đây cần được đánh dấu chưa làm/đạt/chưa đạt trong `docs/verification.md` sau khi có triển khai; hiện tất cả là **chưa làm**. Không thay bằng lời khẳng định chung rằng ứng dụng chạy tốt.

| Mã | Tình huống và kết quả mong đợi |
|---|---|
| AUTH-01 | Đăng ký tạo CUSTOMER; gửi thêm role=ADMIN không được nâng quyền |
| AUTH-02 | Chưa đăng nhập đọc API riêng bằng GET trả 401; CUSTOMER đọc API admin trả 403 |
| AUTH-03 | Khách truy cập/sửa đơn của người khác trả 404; thiếu CSRF không ghi được dữ liệu |
| BOOK-01 | Đặt khung hợp lệ không thuê dụng cụ; tổng tiền bằng giá sân được backend chốt |
| BOOK-02 | Đặt kèm hai vợt; tổng tiền và từng snapshot đúng, chủ đơn lấy từ session |
| BOOK-03 | Giờ quá khứ, lệch đầu giờ, ngoài 06:00–22:00 hoặc vượt 30 ngày bị từ chối |
| BOOK-04 | Hai transaction đặt cùng sân/giờ: đúng một đơn thành công, một xung đột; không có dòng thuê mồ côi |
| BOOK-05 | Hai khung liền kề 18:00–19:00 và 19:00–20:00 cùng sân đều hợp lệ |
| BOOK-06 | Gửi lại requestKey cùng dữ liệu trả cùng đơn; đổi dữ liệu với key cũ trả 409 |
| RENT-01 | Hai sân khác nhau tranh số vợt cuối: tổng phân bổ không vượt tồn |
| RENT-02 | quantity âm/0, trùng equipmentTypeId trong request hoặc dụng cụ inactive bị từ chối |
| RENT-03 | Đơn trước quá giờ nhưng chưa trả: đơn sau không check-in/giao thiếu dụng cụ; không ghi dở một phần |
| STATE-01 | Đúng mốc 120 phút được khách hủy; ít hơn không được; đơn hủy giải phóng khả dụng |
| STATE-02 | Nhận sân ngoài cửa sổ hoặc khi sân còn đơn CHECKED_IN bị từ chối |
| STATE-03 | Gửi lại check-in/return không cộng giao/trả lần hai; sai thứ tự chuyển trạng thái trả 409 |
| STATE-04 | Chưa thu đủ hoặc chưa trả hết dụng cụ thì không hoàn thành được |
| CASH-01 | Chỉ thu khi CHECKED_IN, amount từ snapshot; hai lần gửi chỉ có một payment_record |
| DATA-01 | Đổi tên/giá sân/dụng cụ không đổi thông tin snapshot của đơn cũ |
| DATA-02 | Tạo closure tranh cùng lúc với đặt sân không sinh hai lịch xung đột |
| DATA-03 | Giảm tồn/ngừng cho thuê khi có phân bổ còn hiệu lực hoặc món chưa trả bị từ chối |
| DATA-04 | Lúc 10:05, đơn CONFIRMED 10:00–11:00 chưa check-in vẫn chặn giảm tồn/ngừng cho thuê; không lọc chỉ startsAt > now |
| UI-01 | Hiển thị đúng tải/trống/lỗi; 409 không bị hiện thành công; trang admin bị chặn ở frontend và backend |
| REPORT-01 | Giá trị đơn chưa thu không cộng vào tiền đã thu; lọc ngày đúng múi giờ cơ sở |
| RUN-01 | Clone sạch + volume mới chạy được theo README; migration/seed không cần thao tác SQL thủ công |
| RUN-02 | Khởi động lại giữ dữ liệu; seed không tạo trùng; có thể đổi cổng APP_PORT |

Kiểm thử ưu tiên: nghiệp vụ trạng thái/giá/hủy, integration quyền và transaction, PostgreSQL thật cho các ca cạnh tranh. Có thể dùng Testcontainers hoặc DB test riêng; agent chọn theo môi trường và ghi cách chạy. H2 hoặc mock repository không thay thế bằng chứng khóa/ràng buộc PostgreSQL. Không viết hàng loạt test getter/setter chỉ để tăng số lượng.

Với mỗi lượt xác minh ghi ngày, commit nếu có, môi trường/version, lệnh chính xác, exit code và tóm tắt kết quả. Ghi riêng kiểm tra tự động và thao tác demo thủ công. Nếu chưa có Docker hoặc mạng để tải dependency, ghi điều gì đã/chưa chứng minh; không đánh dấu RUN-01 đạt.

## 20. Bàn giao cho agent tiếp theo

### Trình tự tiếp tục

1. Đọc file này, README gốc repository và AGENTS.md áp dụng nếu có. Kiểm tra thư mục và git status thực tế; snapshot 'chỉ có tài liệu' có thể đã cũ sau những phiên tiếp theo.
2. Báo lại ngắn gọn: đề tài đã chốt, làm cá nhân, Java/PostgreSQL, VNPay để sau; các lựa chọn chi tiết vẫn là đề xuất. Không yêu cầu người dùng gửi source thanh toán.
3. Kiểm tra chấp thuận thiết kế trong hội thoại hiện tại và nhật ký. Chỉ khi chưa có, trình bày phạm vi thu gọn và xin duyệt một lần; không yêu cầu duyệt lại thiết kế đã chấp thuận. Có thể hỏi kèm hạn nộp/rubric; thiếu hai thông tin đó không cản việc đọc tài liệu và chuẩn bị kế hoạch dự thảo, nhưng không tự nhận đã biết yêu cầu môn học.
4. Sau khi được duyệt, tạo `docs/implementation-plan.md` gồm từng lát cắt chạy được, file dự kiến và tiêu chí hoàn thành. Không viết toàn bộ UI trước rồi mới kiểm tra backend.
5. Ưu tiên: scaffold chạy được/DB migration; tài khoản và quyền; một luồng đặt sân; cạnh tranh sân/dụng cụ; check-in/trả/thu tiền; quản trị/thống kê; Docker và tài liệu/demo.
6. Mỗi lát cắt chạy kiểm tra phù hợp, cập nhật `docs/verification.md`; thay đổi yêu cầu phải cập nhật tài liệu này. Không coi patch thành công là build/test thành công.
7. Kết thúc phiên ghi tiến độ cụ thể, file đã đổi, lệnh đã chạy, vấn đề chưa giải quyết và bước kế tiếp vào mục 'Nhật ký bàn giao'. Không lưu secret trong ghi chú.

### Prompt chuyển sang máy khác

```text
Hãy tiếp tục dự án SportHub trong thư mục KyThuatLapTrinhHuongDoiTuong.
Đọc DE_XUAT_DU_AN.md trước và kiểm tra trạng thái source thực tế.
Đây là bài cá nhân, backend Java, PostgreSQL, có frontend và dự kiến Docker.
Tích hợp cổng thanh toán/VNPay để sau; không cần tìm source thanh toán.
Phân biệt quyết định đã xác nhận với mặc định đề xuất trong tài liệu.
Nếu thiết kế chưa được duyệt, trình bày phạm vi để tôi duyệt trước khi code.
Nếu tôi đã duyệt trong cuộc trao đổi hiện tại, lập kế hoạch rồi thực hiện
từng lát cắt; ưu tiên đơn đặt sân xuyên suốt, chống đặt trùng, tồn dụng cụ
và phân quyền. Không mở rộng sang marketplace, ví, chat hoặc mobile.
Cập nhật kế hoạch, bằng chứng kiểm thử và nhật ký bàn giao theo tiến độ.
```

Chuyển toàn bộ repository hoặc tối thiểu thư mục dự án; chỉ gửi đường dẫn file trên máy cũ không giúp agent máy khác đọc được. Nếu dùng Git, cần commit và push tài liệu/source bằng quy trình của người dùng trước khi máy khác clone/pull; tài liệu này không tự thực hiện commit/push.

### Nhật ký bàn giao

| Ngày | Đã làm | Đã kiểm chứng | Chưa làm / bước kế tiếp |
|---|---|---|---|
| 2026-10-27 | Ghi nhận bài cá nhân; mở rộng yêu cầu, mặc định nghiệp vụ, dữ liệu, API, tiêu chí nghiệm thu và hướng dẫn tiếp tục | Rà soát độc lập bằng agent chỉ đọc file: phát hiện một khoảng trống về đơn đã bắt đầu chưa nhận sân; đã bổ sung định nghĩa phân bổ hiệu lực và DATA-04. Kiểm tra cấu trúc/chỉ mục/đường dẫn bằng script; không có bằng chứng ứng dụng | Chưa lập trình, chưa build/test/Compose; cần duyệt thiết kế và lập kế hoạch |
| 2026-11-03 | Bổ sung thiết kế package/lớp/DTO, transaction, API và thứ tự triển khai trong THIET_KE_CODE.md; tạo context.md | Đối chiếu thiết kế với quy tắc và endpoint của đề xuất; chưa có bằng chứng runtime | Xác nhận phạm vi triển khai/rubric và các mặc định; chưa tạo source ứng dụng |
