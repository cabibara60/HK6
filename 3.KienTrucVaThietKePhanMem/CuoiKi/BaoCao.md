# BÁO CÁO CUỐI KỲ

## HỆ THỐNG ĐẶT LỊCH SỬA CHỮA XE

Học viện Công nghệ Bưu chính Viễn thông · Khoa Công nghệ Thông tin

Môn học: Kiến trúc và Thiết kế phần mềm

Nhóm thực hiện: 04 thành viên

Phụ trách tổng hợp: Nguyễn Đức Anh · Mã sinh viên: K24DTCN115

Giảng viên: ThS. Lâm Duy Quý

Hà Nội, tháng 11 năm 2026

<!-- page -->
# MỤC LỤC

{{TOC}}

<!-- page -->
# PHÂN CÔNG THỰC HIỆN BÁO CÁO

Nhóm gồm bốn thành viên. Nguyễn Đức Anh phụ trách phần kiến trúc Backend, API, bảo mật và tổng hợp báo cáo, với khối lượng dự kiến 40%. Ba thành viên còn lại mỗi người phụ trách 20%. Tỷ lệ được phân bổ theo độ phức tạp và trách nhiệm đối chiếu các phần, không chỉ theo số trang viết.

| Thành viên | Tỷ lệ dự kiến | Phần báo cáo phụ trách | Sản phẩm bàn giao |
| --- | --- | --- | --- |
| Nguyễn Đức Anh — K24DTCN115 | 40% | Chương 2: kiến trúc BE, thành phần, lớp, DI, mẫu thiết kế, luồng và giao dịch; Chương 4: API và bảo mật; mở đầu, kết luận, tổng hợp toàn bài | Các sơ đồ BE; hợp đồng API; quy tắc giao dịch/phân quyền; bản báo cáo thống nhất, mục lục và tài liệu tham khảo |
| Thành viên 2 — bổ sung họ tên, MSSV | 20% | Chương 1: khảo sát, tác nhân, yêu cầu, quy tắc và ca sử dụng; mục 6.2–6.3: kế hoạch kiểm thử, tiêu chí nghiệm thu | Sơ đồ use case; đặc tả nghiệp vụ; ma trận kiểm thử đối chiếu yêu cầu |
| Thành viên 3 — bổ sung họ tên, MSSV | 20% | Chương 3: cơ sở dữ liệu, ERD, từ điển dữ liệu, ràng buộc/chỉ mục; mục 6.1: mô hình triển khai | ERD và bảng dữ liệu; phương án truy vấn; sơ đồ triển khai |
| Thành viên 4 — bổ sung họ tên, MSSV | 20% | Chương 5: thiết kế FE, cấu trúc trang, trạng thái giao diện, luồng khách hàng và nhân viên | Ba thiết kế màn hình; mô tả thao tác, xử lý lỗi và liên kết màn hình với API |

Nguyễn Đức Anh chủ trì đối chiếu trạng thái lịch, tên trường dữ liệu và mã lỗi giữa BE, CSDL và FE. Mỗi thành viên chịu trách nhiệm chỉnh sửa phần mình viết khi phát hiện khác biệt; người tổng hợp kết nối nội dung và kiểm tra bản cuối trước khi nộp.

Thành viên 2 phối hợp với người phụ trách BE để kiểm tra mỗi yêu cầu có luồng xử lý và ca kiểm thử tương ứng. Thành viên 3 đối chiếu khóa ngoại, trạng thái và phân bổ ô lịch với giao dịch của BE. Thành viên 4 sử dụng cùng tên trường và mã lỗi trong hợp đồng API để thiết kế giao diện.

Đây là phân công dự kiến cho việc hoàn thiện báo cáo, chưa phải bảng xác nhận đóng góp thực tế. Trước khi nộp, nhóm bổ sung họ tên/MSSV của ba thành viên còn lại và xác nhận tỷ lệ theo công việc đã hoàn thành. Các ca kiểm thử trong báo cáo vẫn là kế hoạch cho giai đoạn triển khai ứng dụng.

<!-- page -->
# MỞ ĐẦU

Khách hàng thường đặt lịch sửa xe qua điện thoại hoặc tin nhắn. Khi nhiều người cùng hỏi một khung giờ, nhân viên phải kiểm tra sổ ghi chép, vị trí sửa chữa và lịch kỹ thuật viên. Nếu thông tin cập nhật chậm, gara có thể nhận quá khả năng phục vụ hoặc bỏ sót yêu cầu thay đổi lịch. Khách hàng cũng khó biết xe đã được tiếp nhận hay đang sửa.

Đề tài xây dựng bản thiết kế một hệ thống đặt lịch cho gara, từ lúc khách chọn dịch vụ đến khi xe được bàn giao. Trọng tâm là mô hình kiến trúc, trách nhiệm của các thành phần, tính nhất quán của lịch và sự phối hợp giữa Backend (BE) với Frontend (FE). Các màn hình trong báo cáo là bản thiết kế, chưa phải ảnh chụp ứng dụng đã triển khai.

## Cơ sở xây dựng báo cáo

| Tài liệu có sẵn | Nội dung kế thừa | Vị trí áp dụng |
| --- | --- | --- |
| B1.pdf; bài thực hành 1 | Thành phần hệ thống; Client–Server; phân lớp | Chương 1, 2 |
| B2.pdf; bài thực hành 2 | Component Diagram; interface; luồng qua các thành phần | Mục 2.2, 2.6 |
| B3.1.pdf; bài thực hành 3 | DI/IoC; vòng đời đối tượng; Singleton, Factory Method, Builder, Prototype | Mục 2.4, 2.5 |
| Đề kiểm tra giữa kỳ số 1 | Tham khảo cách trình bày thiết kế và vận dụng mẫu | Đối chiếu phạm vi học phần |

Tại thời điểm lập báo cáo, thư mục môn học chưa cung cấp đề cuối kỳ riêng. Các quy tắc thời gian, quy mô gara và lựa chọn công nghệ dưới đây là giả định thiết kế cho đề tài, không được xem là yêu cầu đã xác nhận từ giảng viên. Báo cáo kế thừa cách tổ chức của bài đặt phòng khách sạn, đồng thời thay đối tượng nghiệp vụ bằng xe, khoang sửa chữa, dịch vụ và lịch hẹn. [1]–[7]

<!-- page -->
# CHƯƠNG 1. KHẢO SÁT VÀ YÊU CẦU

## 1.1. Phạm vi và tác nhân

Hệ thống phục vụ một gara sửa chữa ô tô với bốn khoang làm việc. Khách đặt dịch vụ có thời lượng ước tính trước; trường hợp chưa xác định hỏng hóc được đặt lịch kiểm tra ban đầu 30 phút. Một lịch hẹn sử dụng liên tục một khoang. Thời gian sửa thực tế có thể khác thời gian dự kiến, nên phát sinh kéo dài phải được nhân viên điều phối lại trước khi chiếm thêm khung giờ.

| Tác nhân | Mục tiêu và quyền chính |
| --- | --- |
| Khách hàng | Quản lý xe của mình; đặt, xem, đổi hoặc hủy lịch đủ điều kiện; theo dõi tiến độ |
| Lễ tân | Xem lịch toàn gara; tạo lịch thay khách; xác nhận; tiếp nhận xe; phân công; bàn giao |
| Kỹ thuật viên | Xem lịch được giao; cập nhật bắt đầu sửa, kết quả và hoàn tất sửa |
| Quản trị viên | Quản lý tài khoản, vai trò, dịch vụ, khoang và giờ mở cửa; xem báo cáo tổng hợp |

Phạm vi chính gồm tài khoản, hồ sơ xe, danh mục dịch vụ, lịch trống, lịch hẹn, phân công và nhật ký trạng thái. Thanh toán được thực hiện tại gara; hệ thống chỉ lưu giá dự kiến và ghi chú bàn giao. Cổng thanh toán trực tuyến, kho phụ tùng, kế toán, định vị cứu hộ và quản lý nhiều chi nhánh nằm ngoài phạm vi phiên bản này.

Gara dự kiến mở cửa 08:00–12:00 và 13:00–17:00, theo múi giờ Asia/Ho_Chi_Minh. Một ô lịch dài 30 phút; lịch không được chạy xuyên giờ nghỉ. Cửa sổ đặt lịch là 30 ngày. Khách đặt trước ít nhất hai giờ và tự đổi/hủy trước giờ hẹn ít nhất hai giờ. Nhân viên được xử lý ngoại lệ trước khi tiếp nhận xe, phải ghi lý do và vẫn tuân thủ kiểm tra sức chứa.

<!-- page -->
## 1.2. Yêu cầu chức năng và chất lượng

| Mã | Yêu cầu chức năng | Kết quả quan sát được |
| --- | --- | --- |
| FR01 | Đăng ký, đăng nhập và đăng xuất | Có phiên hợp lệ; phản hồi lỗi không tiết lộ tài khoản |
| FR02 | Quản lý hồ sơ xe | Khách chỉ đọc/sửa xe thuộc tài khoản mình |
| FR03 | Xem dịch vụ và lịch trống | Hiện giá dự kiến, thời lượng và giờ bắt đầu có thể đặt |
| FR04 | Tạo lịch hẹn | Sinh mã hẹn; giữ đủ ô lịch trong một giao dịch |
| FR05 | Đổi và hủy lịch | Kiểm tra hạn; cập nhật lịch; trả lại ô cũ đúng lúc |
| FR06 | Xác nhận, tiếp nhận và phân công | Lễ tân thấy lịch theo ngày; kỹ thuật viên không bị trùng ca |
| FR07 | Cập nhật tiến độ sửa chữa | Chỉ tác nhân hợp lệ chuyển trạng thái hợp lệ |
| FR08 | Quản trị danh mục và lịch làm việc | Dịch vụ ngừng nhận không xuất hiện khi đặt mới |
| FR09 | Tra cứu lịch sử và thống kê | Lọc theo khoảng ngày; phân trang; đếm đúng trạng thái |
| FR10 | Ghi nhận thay đổi | Có người thao tác, thời điểm, trạng thái trước/sau và lý do |

Các chỉ tiêu sau là mục tiêu kiểm thử, chưa phải số liệu đo của ứng dụng: truy vấn lịch trống có p95 dưới một giây và tạo lịch có p95 dưới hai giây trong môi trường thử đã công bố; tải tham chiếu 50 phiên đồng thời, dữ liệu 10.000 lịch hẹn. Kết quả phải báo kèm cấu hình máy, số kết nối và tỷ lệ lỗi để tránh diễn giải thiếu căn cứ.

Giao diện hỗ trợ màn hình từ 360 px; trường nhập có nhãn; trạng thái được biểu đạt bằng chữ cùng màu sắc. Backend phải kiểm tra quyền ở từng đối tượng, tránh đặt trùng khi có nhiều yêu cầu đồng thời, và không ghi mật khẩu, cookie phiên hoặc số điện thoại đầy đủ vào log kỹ thuật. Sao lưu cơ sở dữ liệu và thử khôi phục là điều kiện trước khi dùng với dữ liệu thật.

<!-- page -->
## 1.3. Quy tắc nghiệp vụ

| Mã | Quy tắc | Cách bảo đảm trong thiết kế |
| --- | --- | --- |
| BR01 | Một khoang chỉ phục vụ một xe tại một thời điểm | Ô khoang được khóa và gán nguyên tử trong DB |
| BR02 | Một xe không có hai lịch đang giữ chỗ bị giao nhau | Khóa bản ghi xe trước khi kiểm tra và đặt/đổi lịch |
| BR03 | Tổng thời lượng là tổng thời lượng các dịch vụ, bội số 30 phút | BE tính lại từ danh mục; kiểm tra các ô liên tiếp |
| BR04 | Giá trong lịch cũ không đổi khi cập nhật bảng giá | Lưu ảnh chụp tên, giá, thời lượng trong appointment_service |
| BR05 | Khách chỉ thao tác xe và lịch thuộc mình | Lấy customer_id từ phiên và truy vấn theo chủ sở hữu |
| BR06 | Lịch PENDING cũng giữ chỗ | Xác nhận không cấp phát lần hai; hủy/từ chối mới trả chỗ |
| BR07 | Đổi lịch phải thành công toàn bộ | Lấy đủ chỗ mới và trả chỗ cũ trong cùng transaction |
| BR08 | Một kỹ thuật viên chỉ nhận một công việc tại mỗi ô giờ | technician_slot có khóa duy nhất theo người và thời điểm |
| BR09 | Kéo dài ca phải có chỗ và người sẵn sàng | Kiểm tra bổ sung ô khoang, ô kỹ thuật viên trong transaction |
| BR10 | Không xóa cứng dữ liệu đã được lịch hẹn tham chiếu | Vô hiệu hóa danh mục/tài khoản; giữ lịch sử |

Khoảng thời gian dùng quy ước [start, end): lịch kết thúc 10:00 không xung đột lịch bắt đầu 10:00. Mọi phép kiểm tra dùng cùng quy ước. Dữ liệu ngày giờ được lưu theo UTC; API nhận/đưa ra thời gian có offset và FE hiển thị theo giờ Việt Nam. Mốc hai giờ được so sánh với thời gian máy chủ, không dựa vào đồng hồ trình duyệt.

Hệ thống nhận nhiều dịch vụ trong một lần đặt nhưng không hỗ trợ hai xe trong cùng một lịch. Thời lượng sửa ước tính là thông tin để phân bổ nguồn lực; báo giá cuối cùng được thỏa thuận tại gara và không được tự suy ra từ tổng tiền dự kiến trên màn hình.

<!-- page -->
## 1.4. Sơ đồ ca sử dụng

![Hình 1.1. Các ca sử dụng chính và tác nhân](assets/01_usecase.png)

Khách hàng sử dụng nhóm chức năng tự phục vụ. Lễ tân điều phối lịch theo ngày và xử lý ngoại lệ có lý do. Kỹ thuật viên chỉ cập nhật công việc được giao. Quản trị viên quản lý cấu hình; vai trò quản trị không mặc nhiên thay thế kỹ thuật viên khi cập nhật kết quả sửa chữa.

Đặt lịch, đổi lịch và kéo dài ca đều sử dụng cùng quy tắc kiểm tra khả dụng. Phân quyền nằm ở Backend; việc ẩn một nút trên Frontend chỉ giúp người dùng thao tác đúng, không thay thế kiểm tra quyền.

<!-- page -->
## 1.5. Đặc tả các ca sử dụng trọng tâm

| Thuộc tính | UC01 — Đặt lịch sửa chữa |
| --- | --- |
| Tác nhân | Khách hàng đã đăng nhập |
| Tiền điều kiện | Xe thuộc khách; dịch vụ hoạt động; có giờ mở cửa trong 30 ngày tới |
| Luồng chính | Chọn xe → chọn dịch vụ → lấy lịch trống → chọn giờ → kiểm tra thông tin → gửi yêu cầu → nhận mã hẹn PENDING |
| Xử lý BE | Xác thực chủ xe; tính giá/thời lượng; khóa xe và ô lịch; kiểm tra lại; lưu lịch, dịch vụ, lịch sử; commit |
| Ngoại lệ | Hết chỗ: 409 và chọn giờ khác; dữ liệu sai: 400; sai quyền: 404 cho đối tượng của khách khác |
| Hậu điều kiện | Một lịch được lưu cùng các ô đã giữ; thất bại thì không có dữ liệu dở dang |

| Thuộc tính | UC02 — Đổi lịch / UC03 — Hủy lịch |
| --- | --- |
| Tiền điều kiện | Lịch thuộc khách; PENDING hoặc CONFIRMED; còn ít nhất hai giờ trước giờ cũ |
| Đổi lịch | Giữ nguyên xe và dịch vụ; chọn giờ mới; khóa hợp nhất ô cũ/mới; cập nhật nguyên tử; đưa về PENDING; bỏ phân công cũ |
| Hủy lịch | Gửi lý do; chuyển CANCELLED; trả ô khoang và ô kỹ thuật viên; ghi lịch sử |
| Ngoại lệ | Quá hạn: 422; trạng thái đã đổi bởi nhân viên: 409; giờ mới hết chỗ: giữ nguyên lịch cũ |
| Hậu điều kiện | FE tải lại dữ liệu từ BE; không tự giả định đã đổi/hủy khi mất phản hồi |

UC04 — Phân công kỹ thuật viên: lễ tân chọn lịch CONFIRMED hoặc CHECKED_IN, chọn người đang làm việc, rồi gửi yêu cầu. BE kiểm tra toàn bộ khoảng thời gian trước khi gán các ô của người mới và giải phóng phân công cũ. Hai yêu cầu tranh cùng kỹ thuật viên không được cùng thành công. Nếu cần đổi kỹ thuật viên khi đang sửa, nhân viên kết thúc phân công hiện tại theo quy trình riêng; thao tác đổi trực tiếp không nằm trong phiên bản này.

<!-- page -->
# CHƯƠNG 2. THIẾT KẾ KIẾN TRÚC VÀ THÀNH PHẦN

## 2.1. Lựa chọn kiến trúc

Thiết kế sử dụng Client–Server kết hợp phân lớp. FE React giao tiếp với một ứng dụng BE Java/Spring qua REST/JSON; BE truy cập MySQL. Các module nằm trong một tiến trình triển khai nhưng có trách nhiệm và interface riêng. Đây là cách tổ chức phù hợp quy mô một gara và thuận lợi khi cần một transaction bao trùm lịch hẹn, ô lịch và lịch sử thao tác.

| Phương án | Lợi ích | Chi phí / rủi ro | Quyết định |
| --- | --- | --- | --- |
| Một BE phân lớp, chia module | Dễ chạy; một DB; xử lý đặt lịch nguyên tử | Phải giữ ranh giới module để tránh phụ thuộc chéo | Chọn cho phiên bản đầu |
| Microservices | Có thể triển khai và mở rộng riêng từng dịch vụ | Giao dịch phân tán; đồng bộ dữ liệu; vận hành nhiều dịch vụ | Chưa cần với phạm vi hiện tại |
| Một ứng dụng ghép UI với xử lý dữ liệu | Ít thành phần ban đầu | Khó thay FE; dễ trộn quy tắc nghiệp vụ với trang giao diện | Không chọn cho yêu cầu tách BE/FE |

Backend được chia thành lớp API, lớp nghiệp vụ, lớp truy cập dữ liệu và lớp lưu trữ. Controller nhận DTO, xác thực cấu trúc và chuyển cho service. Service kiểm tra quy tắc, điều phối transaction và gọi repository. Repository thực hiện truy vấn có tham số. Entity mô tả dữ liệu; DTO biểu diễn hợp đồng với FE, tránh trả thẳng entity có quan hệ lồng nhau hoặc trường nội bộ. Cấu trúc này kế thừa bài thực hành 1 và 2. [1][2][4][5]

Lựa chọn công nghệ ở mức thiết kế: Java/Spring Boot, Spring Security, React/TypeScript và MySQL/InnoDB. Phiên bản cụ thể sẽ được khóa khi tạo mã nguồn. Báo cáo không tuyên bố đã xây dựng hoặc kiểm thử một bộ ứng dụng chạy được.

<!-- page -->
## 2.2. Sơ đồ thành phần và interface

![Hình 2.1. Thành phần FE, BE và lưu trữ](assets/02_components.png)

| Interface | Bên cung cấp | Trách nhiệm |
| --- | --- | --- |
| AuthApi / AuthService | Identity | Đăng nhập, phiên và vai trò |
| VehicleApi / VehicleService | Customer & Vehicle | Hồ sơ xe và quyền sở hữu |
| CatalogApi / CatalogService | Catalog | Dịch vụ, giá và thời lượng hiện hành |
| AvailabilityQuery | Scheduling | Tìm ô trống; kết quả có thể thay đổi trước khi đặt |
| AppointmentCommand | Appointment | Đặt/đổi/hủy; chuyển trạng thái; điều phối transaction |
| AssignmentService | Workforce | Kiểm tra ca làm và phân công kỹ thuật viên |

AppointmentService là điểm điều phối nghiệp vụ, gọi SchedulingService và AssignmentService bằng interface. Các service tham gia cùng transaction của lệnh đang xử lý, không mở transaction độc lập để ghi một phần công việc. Một thay đổi thất bại phải rollback cả lịch hẹn lẫn tài nguyên. Sơ đồ không ngụ ý mỗi module là một máy chủ riêng.

<!-- page -->
## 2.3. Thiết kế lớp và cấu trúc Backend

![Hình 2.2. Các lớp trung tâm của nghiệp vụ đặt lịch](assets/03_classes.png)

Package gốc dự kiến là vn.edu.ptit.garage. Các module identity, vehicle, catalog, appointment và scheduling chứa các lớp api, service, repository và model tương ứng. Thành phần dùng chung chỉ gồm cấu hình, xử lý lỗi và các kiểu dữ liệu thực sự được nhiều module sử dụng; không gom toàn bộ nghiệp vụ vào một CommonService.

AppointmentController phụ thuộc AppointmentService qua constructor. Service nhận repository và các chính sách cần dùng; không tự tạo kết nối DB. BaySlotRepository cung cấp phương thức truy vấn ô có khóa, còn AppointmentRepository cung cấp truy vấn theo chủ sở hữu và version. Những interface này tạo điểm thay thế trong kiểm thử mà không che giấu quy tắc đặt lịch sau một lớp trừu tượng quá rộng.

Các collection dịch vụ được tải chủ động khi hiển thị chi tiết. Màn hình danh sách dùng DTO projection và phân trang; tránh duyệt từng lịch rồi tải xe, khách và dịch vụ riêng, vì cách đó dễ sinh N+1 truy vấn.

<!-- page -->
## 2.4. Dependency Injection và vòng đời đối tượng

Bài thực hành 3 tự xây container để minh họa Singleton, Scoped và Transient. Trong phương án Spring, constructor injection được dùng để truyền dependency; IoC container của framework đảm nhiệm khởi tạo và liên kết bean. Không bê nguyên vòng đời DBConnection của ví dụ console sang ứng dụng web. [3][6][8]

| Đối tượng | Vòng đời dự kiến | Lý do và giới hạn |
| --- | --- | --- |
| Controller, service, repository | Singleton bean, không giữ trạng thái của request | Có thể dùng chung khi chỉ chứa dependency và cấu hình |
| DataSource | Một bean dùng chung, quản lý pool kết nối | Chia sẻ pool; không chia sẻ một Connection đang mở |
| EntityManager / transaction context | Gắn với transaction qua proxy của framework | Tách đơn vị công việc; không đặt entity của khách vào biến static |
| DTO, command, builder | Tạo mới cho mỗi thao tác | Tránh dữ liệu của request trước lọt sang request sau |
| Người dùng hiện tại | Đọc từ security context của request | Không lưu customer_id vào field của singleton service |

Ví dụ phụ thuộc: AppointmentService(AppointmentRepository, BaySlotRepository, VehicleRepository, Clock). Clock được truyền vào để kiểm thử mốc thời gian hai giờ mà không phải chờ thời gian thực. Constructor làm rõ các điều kiện cần để một service hoạt động; số dependency quá lớn là dấu hiệu cần xem lại trách nhiệm.

Một service singleton chỉ an toàn khi không lưu dữ liệu thay đổi theo khách hàng. Các biến như selectedVehicle, currentAppointment hoặc mutable List dùng chung không được giữ trong service. Bean scope singleton của Spring cũng không có nghĩa là một bản duy nhất trên mọi máy chủ; khi BE chạy nhiều instance, khóa trong DB vẫn là cơ chế bảo vệ lịch. [8][9]

<!-- page -->
## 2.5. Vận dụng các mẫu thiết kế

| Mẫu | Vị trí áp dụng | Giá trị và điều cần tránh |
| --- | --- | --- |
| Singleton | Bean cấu hình và DataSource do container quản lý | Một cấu hình/pool trong mỗi container; không dùng static Connection |
| Factory Method | AppointmentCreator và hai lớp CustomerAppointmentCreator, ReceptionAppointmentCreator | Hai nguồn tạo lịch có cách kiểm tra người đặt khác nhau; cùng gọi lõi đặt lịch |
| Builder | AppointmentDraft.Builder | Tập hợp dữ liệu lịch trước khi kiểm tra; không cho builder tự ghi DB |
| Prototype | ServicePackageTemplate.copy() | Sao chép mẫu gói dịch vụ để soạn gói mới, không sao chép lịch đã đặt |

Factory Method được mô tả đúng bằng phương thức tạo có thể được lớp con ghi đè: AppointmentCreator định nghĩa createDraft(command); CustomerAppointmentCreator xác định chủ xe từ phiên, còn ReceptionAppointmentCreator nhận khách do nhân viên chọn sau khi kiểm tra quyền. Cả hai trả AppointmentDraft rồi đi qua cùng AppointmentService. Một hàm switch chọn lớp đơn thuần sẽ là Simple Factory, không được dùng để gọi thay cho cấu trúc Factory Method trong bài này.

Builder giúp gom vehicleId, serviceIds, startAt, note và người thao tác thành bản nháp. build() kiểm tra trường bắt buộc; service vẫn kiểm tra quyền, giá và lịch trống bằng dữ liệu mới nhất. Đầu vào không được tự chọn totalPrice, duration hoặc trạng thái CONFIRMED.

Prototype áp dụng cho bản nháp cấu hình gói dịch vụ. copy() sao chép sâu danh sách mục dịch vụ; bỏ id và thông tin thời điểm tạo của mẫu cũ. Sửa bản sao không thay đổi bản gốc. Chức năng này là phần minh họa mở rộng theo bài 3, không phải điều kiện để luồng đặt lịch chính hoạt động. Khi triển khai bản tối thiểu, có thể để phần quản trị mẫu gói sang giai đoạn sau. [3][6]

<!-- page -->
## 2.6. Sơ đồ tuần tự đặt lịch

![Hình 2.3. Tạo lịch và xử lý tranh chấp ô giờ](assets/04_sequence.png)

GET lịch trống chỉ phục vụ lựa chọn trên màn hình. Khoảng thời gian đó có thể được một người khác đặt trước khi khách nhấn xác nhận. Vì vậy, POST tạo lịch luôn kiểm tra lại bên trong transaction; FE không được coi kết quả GET là một lần giữ chỗ.

Khi thành công, BE trả 201 với mã hẹn và trạng thái PENDING sau khi commit. Khi ô đã bị chiếm, BE rollback và trả 409 SLOT_UNAVAILABLE. Nếu kết nối bị mất sau commit, FE tra cứu lịch vừa tạo hoặc gửi lại cùng Idempotency-Key; không tự tạo một yêu cầu mới với khóa khác.

<!-- page -->
## 2.7. Vòng đời lịch hẹn

![Hình 2.4. Trạng thái và chuyển trạng thái được phép](assets/05_states.png)

| Chuyển trạng thái | Người thực hiện | Điều kiện |
| --- | --- | --- |
| PENDING → CONFIRMED / REJECTED | Lễ tân | Xem được lịch; từ chối phải có lý do và trả chỗ |
| PENDING / CONFIRMED → CANCELLED | Khách hoặc lễ tân | Khách đúng hạn; ngoại lệ của nhân viên có lý do |
| CONFIRMED → CHECKED_IN | Lễ tân | Xe đã đến; nhận xe sớm không tự chiếm ô đang có xe khác |
| CHECKED_IN → IN_PROGRESS | Kỹ thuật viên được giao | Đã có phân công hợp lệ; trong khoảng tài nguyên được giữ |
| IN_PROGRESS → READY → COMPLETED | Kỹ thuật viên; sau đó lễ tân | Ghi kết quả sửa; kiểm tra và bàn giao xe |
| CONFIRMED → NO_SHOW | Lễ tân | Quá giờ hẹn ít nhất 30 phút, chưa tiếp nhận xe |

REJECTED, CANCELLED, COMPLETED và NO_SHOW là trạng thái kết thúc. NO_SHOW trả các ô chưa bắt đầu. READY giữ ô đã đặt cho đến khi bàn giao; nếu xe ở lại vượt khoảng dự kiến phải điều phối gia hạn hoặc chuyển sang khu chờ ngoài phạm vi khoang sửa. Khi hoàn tất sớm, chỉ các ô chưa bắt đầu mới có thể trả lại; ô đã đi qua được giữ để phục vụ đối chiếu lịch sử.

Đổi giờ trước khi tiếp nhận đưa lịch về PENDING, giữ nguyên mã hẹn, tăng version và ghi lịch sử. Đây là thao tác điều chỉnh lịch, không phải một đường chuyển trạng thái sửa chữa mới trên sơ đồ.

<!-- page -->
## 2.8. Giao dịch và xử lý yêu cầu đồng thời

Tạo lịch được thực hiện trong một transaction ngắn. Service đọc danh mục đang hoạt động, khóa bản ghi xe để tuần tự hóa các thao tác trên cùng xe, kiểm tra lịch giao nhau, rồi khóa toàn bộ ô khoang cần dùng theo thứ tự id tăng dần. Chỉ khi đủ số ô, tất cả ô mở và chưa bị gán thì mới lưu lịch hẹn, bản chụp dịch vụ và phân bổ ô. Nếu không còn khoang phù hợp, giao dịch kết thúc với lỗi 409. Locking read của InnoDB được dùng trong transaction; khóa được nhả khi commit/rollback. [9][11]

Lệnh đổi lịch khóa bản ghi lịch hẹn và kiểm tra version trước. Sau đó khóa xe, hợp nhất tập ô cũ và mới, khóa theo cùng thứ tự, kiểm tra chỗ mới rồi cập nhật. Khi cần bỏ phân công cũ, các ô kỹ thuật viên cũng được trả trong cùng giao dịch. Bất kỳ lỗi nào đều giữ nguyên lịch cũ. Các lệnh hủy, phân công và gia hạn tuân thủ thứ tự khóa: lịch hẹn → xe → ô khoang → ô kỹ thuật viên, mỗi tập theo id tăng dần.

Hai khách đặt cùng một khoang/giờ: yêu cầu thứ nhất giữ khóa và commit; yêu cầu thứ hai đọc lại sau khi được cấp khóa, thấy ô đã gán và thất bại. Hai yêu cầu đặt cùng xe ở hai khoang khác nhau cũng bị tuần tự hóa nhờ khóa xe. Chỉ dùng synchronized trong Java không bảo vệ được hai instance BE.

Idempotency-Key có ràng buộc duy nhất theo người gọi, tên lệnh và khóa. Bản ghi lưu hash payload chuẩn hóa và appointment_id trong cùng transaction tạo lịch. Khi lặp cùng khóa/cùng payload, trả lại lịch đã tạo; khác payload trả 409 IDEMPOTENCY_CONFLICT. Nếu đụng unique trong transaction, phải rollback rồi đọc kết quả đã commit bằng một transaction mới; không tiếp tục truy vấn trong transaction đã lỗi. Lệnh đổi/hủy dùng version để chống ghi đè; khóa trùng không thay thế kiểm tra quyền.

Transaction không gọi dịch vụ email hay mạng bên ngoài. Phiên bản đầu cung cấp trạng thái ngay trên hệ thống; thông báo tự động là hướng mở rộng. Nếu bổ sung sau này, cần cơ chế gửi sau commit và xử lý lặp rõ ràng, tránh báo đặt lịch thành công trước khi dữ liệu được lưu.

<!-- page -->
# CHƯƠNG 3. THIẾT KẾ CƠ SỞ DỮ LIỆU

## 3.1. Mô hình dữ liệu

![Hình 3.1. Quan hệ giữa các thực thể cốt lõi](assets/06_erd.png)

Một khách hàng có nhiều xe và nhiều lịch hẹn. Một lịch có nhiều dịch vụ thông qua appointment_service. Mỗi ô khoang thuộc một khoang và tại một thời điểm chỉ tham chiếu tối đa một lịch hẹn. Kỹ thuật viên được phân bổ qua technician_slot, tách việc có chỗ sửa với việc có người sửa. Những ô lịch được sinh trước trong cửa sổ 30 ngày dựa trên giờ làm việc.

Sơ đồ thể hiện các thực thể nghiệp vụ chính. role, user_role, session và idempotency_record là các bảng hỗ trợ được mô tả trong từ điển dữ liệu. Khóa ngoại bảo vệ tham chiếu; các quy tắc về chủ xe, giờ mở cửa và chuyển trạng thái vẫn cần kiểm tra trong service.

<!-- page -->
## 3.2. Từ điển dữ liệu: danh mục và người dùng

Các khóa chính dùng BIGINT. Chuỗi dùng utf8mb4. Giá tiền dùng DECIMAL(12,0), đơn vị VND; ngày giờ nghiệp vụ dùng DATETIME(6) lưu UTC theo quy ước của ứng dụng. Những trường không ghi «tùy chọn» là bắt buộc. Các tên bảng trong báo cáo là tên thiết kế, chưa phải migration đã triển khai.

| Bảng | Thuộc tính trọng tâm | Ràng buộc |
| --- | --- | --- |
| app_user | id; full_name VARCHAR(120); email VARCHAR(254); phone VARCHAR(20); password_hash VARCHAR(255); active BOOLEAN; created_at | email chuẩn hóa duy nhất; mật khẩu chỉ lưu hash |
| role / user_role | role(code VARCHAR(30)); user_role(user_id, role_code) | PK ghép user_id + role_code; mã CUSTOMER, RECEPTIONIST, TECHNICIAN, ADMIN |
| vehicle | id; customer_id; plate_normalized VARCHAR(20); brand VARCHAR(60); model VARCHAR(60); year SMALLINT tùy chọn; active | FK customer_id; biển số chuẩn hóa duy nhất; không đổi chủ xe bằng API khách hàng |
| service | id; name VARCHAR(120); description TEXT tùy chọn; price DECIMAL; duration_minutes SMALLINT; active | Giá ≥ 0; thời lượng > 0, chia hết 30 |
| bay | id; code VARCHAR(20); name VARCHAR(80); active | code duy nhất; ngừng khoang không xóa lịch cũ |
| session | id_hash BINARY(32); user_id; csrf_token_hash; created_at; expires_at; revoked_at tùy chọn | Lưu hash định danh phiên; hết hạn/thu hồi thì không chấp nhận |

Thông tin phone dùng để liên hệ, không làm khóa chính của khách. Khi nhân viên tạo lịch thay khách, khách phải có hồ sơ trước. Báo cáo chưa thiết kế chức năng chuyển quyền sở hữu xe; nếu bổ sung, phải xử lý các lịch tương lai và bảo vệ lịch sử của chủ cũ.

Thông tin đăng nhập và hồ sơ khách không đưa vào các DTO dùng cho kỹ thuật viên ngoài phần thực sự cần để nhận diện công việc. Danh sách thống kê chỉ chứa dữ liệu tổng hợp theo quyền.

<!-- page -->
## 3.3. Từ điển dữ liệu: lịch và phân bổ nguồn lực

| Bảng | Thuộc tính trọng tâm | Ràng buộc |
| --- | --- | --- |
| appointment | id; code VARCHAR(30); customer_id; vehicle_id; bay_id; technician_id tùy chọn; start_at; end_at; status VARCHAR(24); estimated_total DECIMAL; note TEXT tùy chọn; version INT; created_by; created_at; updated_at | code duy nhất; FK tương ứng; end > start; version tăng khi thay đổi |
| appointment_service | appointment_id; service_id; name_snapshot VARCHAR(120); price_snapshot DECIMAL; duration_snapshot SMALLINT | PK ghép appointment_id + service_id; không chọn trùng dịch vụ |
| bay_slot | id; bay_id; start_at; end_at; is_open BOOLEAN; appointment_id tùy chọn | UNIQUE(bay_id, start_at); mỗi ô đúng 30 phút |
| technician_slot | id; technician_id; start_at; end_at; is_open BOOLEAN; appointment_id tùy chọn | UNIQUE(technician_id, start_at); người được gán có vai trò kỹ thuật viên |
| appointment_history | id; appointment_id; actor_id; action VARCHAR(40); old_status tùy chọn; new_status; reason TEXT tùy chọn; detail JSON; created_at | Chỉ thêm; detail lưu giờ/người được giao trước và sau khi đổi |
| idempotency_record | actor_id; operation VARCHAR(40); request_key VARCHAR(64); payload_hash BINARY(32); appointment_id; created_at | UNIQUE(actor_id, operation, request_key); liên kết lịch đã tạo |

appointment.bay_id và technician_id cho biết phân công hiện tại; bảng slot thể hiện từng đơn vị thời gian bị chiếm. Service giữ hai phía đồng bộ trong cùng transaction. technician_id có thể rỗng khi chưa phân công; trước khi bắt đầu sửa phải có người và đủ ô được gán.

appointment_history lưu cả điều chỉnh giờ và phân công, kể cả khi trạng thái không đổi. Không ghi toàn bộ request hoặc thông tin xác thực vào trường detail. Dữ liệu mẫu gói dịch vụ dùng trong phần Prototype là bản nháp trong bộ nhớ; chưa đưa vào mô hình lưu trữ cốt lõi.

<!-- page -->
## 3.4. Chỉ mục, truy vấn và toàn vẹn dữ liệu

| Truy vấn thường dùng | Chỉ mục đề xuất | Mục đích |
| --- | --- | --- |
| Khách xem lịch mới nhất | appointment(customer_id, start_at, id) | Lọc theo khách, sắp xếp và phân trang |
| Lễ tân xem lịch theo ngày/trạng thái | appointment(status, start_at, id); appointment(start_at, id) | Phục vụ lọc có hoặc không có trạng thái |
| Kiểm tra giao nhau trên cùng xe | appointment(vehicle_id, start_at) | Thu hẹp tập lịch để kiểm tra end_at và trạng thái |
| Tìm ô khoang trong ngày | UNIQUE bay_slot(bay_id, start_at) | Tra theo khoang và khoảng thời gian |
| Tìm ca của kỹ thuật viên | UNIQUE technician_slot(technician_id, start_at) | Kiểm tra người có thể nhận toàn bộ khoảng |
| Xem lịch sử của một lịch | appointment_history(appointment_id, created_at, id) | Đọc sự kiện theo thứ tự ổn định |

Truy vấn ngày dùng khoảng [đầu ngày, đầu ngày kế tiếp) đã đổi sang UTC; không bọc cột start_at trong DATE() khi có thể dùng điều kiện khoảng. Chỉ mục là đề xuất ban đầu, cần kiểm tra bằng EXPLAIN và dữ liệu thử trước khi bổ sung thêm.

Danh sách lịch lấy một trang DTO với thông tin xe, khách và trạng thái qua truy vấn join phù hợp. Chi tiết một lịch mới tải các dịch vụ và lịch sử. Khi phân trang danh sách lớn, sử dụng cursor gồm start_at và id; id là khóa phụ để các lịch cùng giờ có thứ tự ổn định. Không vừa phân trang entity gốc vừa fetch join collection gây nhân bản hàng.

Ràng buộc FK dùng RESTRICT cho dữ liệu đã được tham chiếu. is_open chỉ được đổi sang false nếu ô không đang gán; thao tác đóng khoang phải khóa và kiểm tra các ô tương lai. Sinh ô dùng khóa duy nhất để chạy lại không nhân đôi. Ô không tồn tại được coi là không khả dụng. Thay đổi giờ mở cửa chỉ ảnh hưởng các ô chưa đặt, không tự hủy lịch của khách.

<!-- page -->
# CHƯƠNG 4. THIẾT KẾ API VÀ BẢO MẬT

## 4.1. Danh mục API

Các đường dẫn dưới đây có tiền tố /api/v1. C là khách, L là lễ tân, K là kỹ thuật viên và Q là quản trị viên. Quyền đọc/ghi cụ thể vẫn được kiểm tra theo đối tượng; ký hiệu vai trò không đồng nghĩa với truy cập mọi bản ghi.

| Phương thức và đường dẫn | Quyền | Kết quả chính |
| --- | --- | --- |
| POST /auth/register; POST /auth/login | Công khai, giới hạn tần suất | 201 tài khoản / 200 phiên |
| GET /auth/csrf | Công khai, gắn phiên | Token để gửi biểu mẫu, kể cả đăng nhập |
| GET /auth/me; POST /auth/logout | Đã đăng nhập | Hồ sơ và vai trò / 204 |
| GET /vehicles; POST /vehicles; PATCH /vehicles/{id} | C | Xe của người gọi |
| GET /services | Công khai | Dịch vụ đang hoạt động |
| GET /availability?date=&serviceIds= | C, L | Giờ bắt đầu còn khả dụng |
| POST /appointments | C | 201 lịch của khách; bắt buộc Idempotency-Key |
| GET /appointments; GET /appointments/{id} | C | Lịch của chính khách |
| PATCH /appointments/{id}/reschedule | C | Giờ mới; version mới |
| POST /appointments/{id}/cancel | C | Lịch CANCELLED |
| GET /staff/appointments | L | Lịch toàn gara theo ngày, trạng thái |
| POST /staff/appointments | L | Tạo thay khách đã có hồ sơ |
| PATCH /staff/appointments/{id}/assignment | L | Phân công/đổi kỹ thuật viên |
| POST /staff/appointments/{id}/transitions | L, K | Chuyển trạng thái theo vai trò |
| PATCH /staff/appointments/{id}/reschedule; POST /staff/appointments/{id}/cancel | L | Ngoại lệ có lý do, kiểm tra sức chứa |
| PATCH /staff/appointments/{id}/extension | L | Gia hạn chỗ và người, tăng version |
| GET /technician/appointments | K | Công việc được phân công |
| GET /admin/summary; CRUD /admin/services, /admin/bays, /admin/users | Q | Thống kê; quản trị có kiểm tra ràng buộc |

Lịch trống chỉ trả giờ bắt đầu và thời lượng, không trả thông tin người đã đặt. BE lựa chọn khoang phù hợp khi tạo lịch; khách không phải hiểu cách đánh số khoang. Những API quản trị dùng thao tác vô hiệu hóa thay cho DELETE đối với bản ghi đã được sử dụng.

<!-- page -->
## 4.2. Hợp đồng dữ liệu và lỗi

Ví dụ yêu cầu tạo lịch; các mã và số tiền dưới đây là dữ liệu minh họa:

```json
POST /api/v1/appointments
Idempotency-Key: 8f9a0db1-4c7e-4ca2-a249-00b9eb3f8218
X-CSRF-Token: <token-cua-phien>
{
  "vehicleId": 12,
  "serviceIds": [3, 5],
  "startAt": "2026-11-20T09:00:00+07:00",
  "note": "Kiem tra phanh va thay dau"
}
```

```json
HTTP 201
{
  "id": 101, "code": "LH-20261120-0101",
  "status": "PENDING", "version": 0,
  "startAt": "2026-11-20T09:00:00+07:00",
  "endAt": "2026-11-20T10:00:00+07:00",
  "estimatedTotal": 650000, "currency": "VND"
}
```

| HTTP | code | FE cần làm |
| --- | --- | --- |
| 400 | VALIDATION_ERROR | Hiển thị lỗi đúng trường từ fieldErrors |
| 401 / 403 | UNAUTHENTICATED / FORBIDDEN | Đăng nhập lại / báo thiếu quyền |
| 404 | NOT_FOUND | Không công khai đối tượng của khách khác |
| 409 | SLOT_UNAVAILABLE / VERSION_CONFLICT | Tải lại lịch trống / bản ghi mới |
| 409 | IDEMPOTENCY_CONFLICT | Không tự gửi lại payload khác với khóa cũ |
| 422 | CANCELLATION_CUTOFF / INVALID_TRANSITION | Giải thích điều kiện nghiệp vụ chưa thỏa |
| 429 / 500 | RATE_LIMITED / INTERNAL_ERROR | Thử lại có kiểm soát / hiển thị mã tra cứu |

Lỗi có cấu trúc {code, message, fieldErrors, traceId}; không trả stack trace hoặc câu SQL. Lệnh đổi/hủy/phân công gửi expectedVersion; BE so sánh trong transaction và tăng version khi thành công. Với cùng một khóa tạo lịch, yêu cầu lặp hợp lệ trả 200 cùng lịch đã tạo, không tạo bản ghi thứ hai.

<!-- page -->
## 4.3. Xác thực, phân quyền và bảo vệ dữ liệu

FE và API được phục vụ dưới cùng một origin qua reverse proxy. Thiết kế chọn phiên phía máy chủ, cookie HttpOnly, Secure, SameSite=Lax. Mã phiên được sinh ngẫu nhiên, thay sau đăng nhập và lưu dạng hash trong bảng session; đăng xuất thu hồi phiên. Các phương thức thay đổi dữ liệu yêu cầu CSRF token và kiểm tra Origin. Cấu hình cụ thể cần được kiểm thử khi triển khai Spring Security. [12]

| Rủi ro | Biện pháp thiết kế | Tình huống phải kiểm tra |
| --- | --- | --- |
| Truy cập lịch/xe người khác | Truy vấn kèm customer_id lấy từ phiên | Khách A đoán id của khách B vẫn nhận 404 |
| SQL injection | ORM hoặc truy vấn tham số; allowlist trường sort | Tên xe, ghi chú và bộ lọc chứa ký tự SQL |
| XSS qua ghi chú | FE hiển thị dưới dạng text; không chèn HTML thô | Ghi chú chứa script không được thực thi |
| CSRF | Token gắn phiên, kiểm tra Origin và cookie phù hợp | Request thay đổi dữ liệu từ origin khác bị từ chối |
| Đoán mật khẩu | Hash thích nghi bằng PasswordEncoder; giới hạn tần suất | Đăng nhập sai liên tục bị giới hạn |
| Gán trường ngoài quyền | DTO có danh sách trường cho phép | Khách gửi role, customerId, totalPrice không thay đổi dữ liệu đó |
| Lộ dữ liệu qua log | Log mã hẹn, actor id, trace id; che dữ liệu cá nhân | Không xuất cookie, password hoặc full request body |

Lễ tân không được cấp quyền quản lý vai trò; kỹ thuật viên chỉ chuyển trạng thái lịch được giao. Báo cáo thống kê theo khoảng ngày cần giới hạn độ dài và phân quyền. Đầu vào ghi chú tối đa 1.000 ký tự; số dịch vụ tối đa 10; số phần tử một trang tối đa 100. Các giới hạn này được đặt ở BE và được FE phản ánh để tránh gửi yêu cầu chắc chắn thất bại.

Thông tin kết nối DB lấy từ môi trường triển khai, không viết vào mã nguồn hoặc tài liệu nộp bài. Tài khoản DB của ứng dụng có quyền cần thiết trên schema riêng, không dùng tài khoản quản trị máy chủ.

<!-- page -->
# CHƯƠNG 5. THIẾT KẾ FRONTEND

## 5.1. Cấu trúc trang và quản lý trạng thái

| Nhóm người dùng | Route FE | Nội dung |
| --- | --- | --- |
| Công khai | /login, /register, /services | Đăng nhập, đăng ký, danh sách dịch vụ |
| Khách hàng | /vehicles, /booking, /appointments | Quản lý xe; tạo lịch; lịch của tôi |
| Khách hàng | /appointments/:id | Tiến độ, dịch vụ, đổi/hủy khi được phép |
| Lễ tân | /staff/calendar, /staff/appointments/:id | Lịch ngày, xác nhận, phân công, tiếp nhận, bàn giao |
| Kỹ thuật viên | /technician/jobs, /technician/jobs/:id | Công việc được giao và cập nhật kết quả |
| Quản trị viên | /admin/services, /admin/bays, /admin/users, /admin/summary | Danh mục, người dùng, báo cáo |

FE chia theo feature: auth, vehicles, booking, appointments, staff, technician và admin. Thành phần dùng chung gồm AppShell, FormField, StatusBadge, ConfirmDialog và ErrorState. Lớp apiClient thêm CSRF token, ánh xạ lỗi và xử lý phiên hết hạn; các component không tự tạo những quy tắc đặt lịch khác với BE.

Luồng đặt lịch giữ state tối thiểu: vehicleId, serviceIds, date, startAt, note và trạng thái gửi. Thời lượng cùng tổng tiền hiển thị được suy ra từ dịch vụ; BE tính lại khi tạo lịch. Thay đổi danh sách dịch vụ hoặc ngày sẽ xóa giờ đang chọn và tải lại lịch trống. Khi hai truy vấn về sai thứ tự, FE bỏ kết quả của truy vấn cũ bằng request id hoặc cơ chế hủy. Cách chia UI thành component và giữ state tối thiểu phù hợp hướng dẫn React. [10]

Role guard điều hướng tới khu vực phù hợp. Dữ liệu do máy chủ quản lý được tải lại sau một lệnh thành công; không cập nhật lạc quan trạng thái đặt chỗ khi chưa có kết quả commit. Idempotency-Key giữ nguyên trong những lần thử lại của cùng một thao tác, và chỉ đổi khi người dùng bắt đầu thao tác tạo lịch mới.

<!-- page -->
## 5.2. Màn hình khách đặt lịch

![Hình 5.1. Thiết kế màn hình đặt lịch trên máy tính](assets/07_customer_ui.png)

Luồng gồm ba bước: xe và dịch vụ; ngày giờ; xác nhận. Thông tin giá ghi rõ là dự kiến. Khung tóm tắt giúp khách đối chiếu trước khi gửi; nút xác nhận chỉ hoạt động khi các trường bắt buộc đã hợp lệ và không có yêu cầu đang xử lý.

Nếu nhận 409 SLOT_UNAVAILABLE, màn hình giữ xe, dịch vụ và ghi chú, bỏ giờ vừa chọn rồi tải lịch trống mới. Khi mạng bị ngắt, thông báo cho biết chưa xác định kết quả; người dùng có thể kiểm tra «Lịch của tôi» hoặc thử lại cùng khóa yêu cầu. Không tự báo thất bại và tạo lịch mới ngay.

Lỗi đầu vào hiển thị ngay dưới trường tương ứng; focus chuyển tới trường lỗi đầu tiên. Các ô giờ có thể chọn bằng bàn phím, có nhãn giờ và trạng thái rõ ràng. Ở màn hình nhỏ, phần tóm tắt xuống dưới biểu mẫu, nút xác nhận đủ lớn và không che nội dung.

<!-- page -->
## 5.3. Màn hình điều phối của lễ tân

![Hình 5.2. Lịch làm việc theo khoang và khung giờ](assets/08_reception_ui.png)

Lễ tân chọn ngày, lọc trạng thái và xem lịch theo khoang. Thẻ lịch hiển thị mã hẹn, biển số, dịch vụ rút gọn, thời gian và trạng thái. Khi mở chi tiết, nhân viên có thể xác nhận, tiếp nhận xe, phân công hoặc bàn giao tùy trạng thái hiện tại.

Các nút xử lý sử dụng version từ dữ liệu đang hiển thị. Nếu một nhân viên khác đã cập nhật trước, FE nhận VERSION_CONFLICT và tải lại chi tiết. Phiên bản đầu dùng chọn giờ từ biểu mẫu khi đổi lịch; thao tác kéo thả trên lịch để cập nhật ngay chưa thuộc phạm vi thiết kế.

Ngoại lệ đổi/hủy sát giờ yêu cầu lý do. Khi gia hạn, FE hiển thị giờ kết thúc mới và đề nghị BE kiểm tra cả khoang lẫn kỹ thuật viên. Nếu không có đủ tài nguyên, không tự chồng lịch; lễ tân cần điều phối các lịch liên quan qua những thao tác riêng có xác nhận.

<!-- page -->
## 5.4. Chi tiết lịch và trải nghiệm trên điện thoại

![Hình 5.3. Chi tiết lịch của khách trên màn hình nhỏ](assets/09_mobile_ui.png)

Trang chi tiết trình bày trạng thái hiện tại, giờ hẹn, xe, dịch vụ và lịch sử cập nhật được phép công khai. Khách nhìn thấy các mốc xác nhận, tiếp nhận, đang sửa, chờ bàn giao và hoàn tất; các ghi chú nội bộ của nhân viên không tự động xuất hiện trong phần này.

| Trạng thái UI | Nội dung cần hiển thị |
| --- | --- |
| Đang tải | Khung giữ chỗ, nhãn đang tải; không hiển thị số liệu mặc định gây hiểu nhầm |
| Chưa có lịch | Giải thích ngắn và đường dẫn đặt lịch |
| Hết phiên | Chuyển đăng nhập, giữ đường dẫn để quay lại; không lưu dữ liệu nhạy cảm |
| Lịch đã đổi ở nơi khác | Tải lại; thông báo thông tin mới; không ghi đè tự động |
| Không còn quyền / không tồn tại | Thông báo chung; quay về danh sách được phép xem |

Màn hình kỹ thuật viên dùng bố cục tương tự, thêm phần kết quả sửa chữa và hành động bắt đầu/hoàn tất. Mỗi thao tác cần kiểm tra trạng thái và người được phân công ở BE. Nút gọi khách không đưa vào màn hình này nếu quyền của kỹ thuật viên không cần thông tin liên hệ trực tiếp.

<!-- page -->
# CHƯƠNG 6. TRIỂN KHAI VÀ KẾ HOẠCH KIỂM THỬ

## 6.1. Mô hình triển khai

![Hình 6.1. Mô hình triển khai đề xuất](assets/10_deployment.png)

Reverse proxy nhận HTTPS và phục vụ tệp FE; đường dẫn /api chuyển tới BE. BE kết nối MySQL qua mạng nội bộ. DB không mở trực tiếp ra Internet. Môi trường phát triển có thể chạy trên một máy với các cổng riêng; môi trường triển khai dùng cùng origin để đơn giản hóa phiên và CSRF.

Quy trình dự kiến gồm build FE, biên dịch và chạy kiểm thử BE, kiểm tra migration trên dữ liệu thử, triển khai cấu hình, kiểm tra sức khỏe và thử một luồng đặt/hủy. Mật khẩu và thông số môi trường không nằm trong repository. Log dùng traceId để nối request với lỗi; bản sao lưu DB có lịch và phải thử phục hồi.

Chưa có lệnh build hoặc kết quả chạy ứng dụng trong báo cáo vì sản phẩm của giai đoạn này là hồ sơ thiết kế. Khi viết mã nguồn, nhóm cần khóa phiên bản công nghệ, bổ sung hướng dẫn chạy và lưu bằng chứng kiểm thử thực tế.

<!-- page -->
## 6.2. Ma trận kiểm thử nghiệp vụ và bảo mật

| Mã | Tình huống | Kết quả mong đợi |
| --- | --- | --- |
| TC01 | Đặt một dịch vụ 30 phút còn chỗ | Một lịch PENDING; đúng một ô được gán |
| TC02 | Đặt nhiều dịch vụ tổng 90 phút | Ba ô liên tiếp cùng khoang; giá từ BE |
| TC03 | Hai người cùng tranh ô cuối | Đúng một lịch thành công; yêu cầu còn lại 409 |
| TC04 | Cùng xe đặt hai khoang cùng giờ | Chỉ một lịch giữ chỗ được tạo |
| TC05 | Gửi lại POST sau mất phản hồi | Cùng Idempotency-Key trả cùng lịch; không nhân đôi |
| TC06 | Cùng khóa nhưng payload khác | 409 IDEMPOTENCY_CONFLICT |
| TC07 | Đổi sang giờ đã hết chỗ | Lỗi 409; giờ cũ và phân công cũ không thay đổi |
| TC08 | Đổi thành công | Ô cũ trả; ô mới giữ; về PENDING; bỏ phân công cũ |
| TC09 | Hủy đúng ngưỡng và sau ngưỡng hai giờ | Đúng ngưỡng được phép; muộn hơn bị từ chối |
| TC10 | Hai lịch gán cùng kỹ thuật viên | Không trùng ô; một lệnh bị từ chối |
| TC11 | Khách A đọc/sửa xe hoặc lịch của B | 404; dữ liệu không đổi |
| TC12 | Kỹ thuật viên sửa lịch chưa được giao | 403; lịch sử không ghi chuyển trạng thái thành công |
| TC13 | Ghi chú chứa script hoặc chuỗi SQL | Hiển thị text; truy vấn không đổi nghĩa |
| TC14 | Thiếu CSRF token hoặc phiên hết hạn | 403 hoặc 401; không có thay đổi dữ liệu |
| TC15 | Danh mục đổi giá sau khi đã đặt | Lịch cũ giữ ảnh chụp giá; lịch mới dùng giá mới |
| TC16 | Dịch vụ 60 phút bắt đầu 11:30 | Bị từ chối vì qua giờ nghỉ 12:00–13:00 |
| TC17 | Hai lệnh dùng cùng expectedVersion | Một lệnh thành công; lệnh còn lại 409 |
| TC18 | Gia hạn ca vào ô đã có lịch khác | Không đổi giờ kết thúc hoặc phân bổ hiện tại |

Đây là kế hoạch kiểm thử cần thực hiện khi có mã nguồn. Trong lần lập báo cáo này chưa chạy TC01–TC18 trên một ứng dụng BE/FE; không gán nhãn PASS cho các ca chỉ mới được thiết kế.

<!-- page -->
## 6.3. Cách kiểm chứng và tiêu chí nghiệm thu

Unit test tập trung vào phép tính thời lượng/giá, hạn đổi hủy, bảng chuyển trạng thái và sao chép sâu của Prototype. Các bài kiểm tra DI xác nhận service nhận đúng dependency và không giữ dữ liệu giữa hai request. Đồng hồ giả lập giúp kiểm tra trước, đúng và sau mốc hai giờ một cách xác định.

Integration test dùng MySQL thật trong môi trường thử, vì mock repository không chứng minh được hành vi khóa. Hai transaction bắt đầu từ hai kết nối riêng và được đồng bộ để tranh cùng ô cuối. Sau khi kết thúc, kiểm tra số lịch thành công, slot được gán và bản ghi history; không chỉ kiểm tra HTTP. Một thử nghiệm khác cố ý gây lỗi sau khi ghi lịch nhưng trước commit để xác nhận không còn lịch hoặc ô giữ chỗ dở dang.

Kiểm thử FE đi qua luồng chọn xe, dịch vụ, ngày, giờ và xác nhận; mô phỏng 409, mạng ngắt, phiên hết hạn và kết quả API về sai thứ tự. Kiểm tra bằng bàn phím, màn hình rộng và chiều rộng 360 px. Kiểm thử tải ghi nhận p50, p95, tỷ lệ lỗi và thời gian chờ khóa; dùng dữ liệu mẫu không chứa thông tin khách thật.

| Điều kiện nghiệm thu | Bằng chứng cần có khi triển khai |
| --- | --- |
| Đặt, đổi, hủy và tiếp nhận đúng | Kết quả TC01–TC09; dữ liệu trước/sau |
| Không trùng tài nguyên | Integration test đồng thời trên DB thật |
| Quyền được giữ ở BE | Kiểm thử API với ít nhất hai khách và hai vai trò nhân viên |
| FE xử lý lỗi rõ ràng | Ảnh/video hoặc kết quả E2E của lỗi 409 và mất mạng |
| Build và triển khai lặp lại được | Phiên bản đã khóa, lệnh chạy, log build/test |

Hồ sơ hiện tại đã xác định điểm kiểm tra cho từng rủi ro chính. Các bước xây dựng mã nguồn, chạy thử với người dùng và đo hiệu năng là công việc tiếp theo; chỉ sau đó mới có thể kết luận hệ thống đáp ứng các chỉ tiêu chất lượng.

<!-- page -->
# KẾT LUẬN

Bản thiết kế mô tả hệ thống đặt lịch sửa chữa xe cho một gara, với bốn nhóm người dùng và luồng từ tạo lịch đến bàn giao. Kiến trúc phân lớp tách giao diện, nghiệp vụ và lưu trữ; các interface giữ trách nhiệm rõ ràng giữa quản lý xe, danh mục, lịch hẹn và phân công.

Phần cần kiểm soát chặt nhất là sự nhất quán của lịch. Thiết kế dùng ô 30 phút, khóa dữ liệu trong transaction, kiểm tra cùng xe và version để tránh xung đột. FE phản ánh kết quả do BE xác nhận, giữ dữ liệu biểu mẫu khi hết chỗ và xử lý mất phản hồi mà không tạo thêm lịch ngoài ý muốn.

Các nội dung Singleton, Factory Method, Builder, Prototype và DI được gắn với trách nhiệm cụ thể theo bài học. Báo cáo cũng chỉ ra giới hạn áp dụng: singleton không thay khóa DB; builder không bỏ qua kiểm tra nghiệp vụ; prototype không được sao chép id của lịch đã tồn tại.

Giai đoạn tiếp theo là xây dựng BE và FE theo hợp đồng đã mô tả, tạo migration, chuẩn bị dữ liệu thử rồi chạy ma trận kiểm thử. Khi phạm vi mở rộng sang nhiều chi nhánh, thanh toán trực tuyến hoặc thông báo ngoài hệ thống, cần bổ sung mô hình nghiệp vụ tương ứng và đánh giá lại transaction, phân quyền cùng cách triển khai.

## Đối chiếu yêu cầu của đề tài

| Nội dung | Vị trí trong báo cáo |
| --- | --- |
| Hệ thống đặt lịch sửa chữa xe | Chương 1 và toàn bộ mô hình nghiệp vụ |
| Thiết kế BE | Chương 2, 3, 4 và mô hình triển khai |
| Thiết kế FE | Chương 5; ba bản thiết kế giao diện |
| Bám bài học và hướng dẫn có sẵn | Bảng nguồn ở mở đầu; kiến trúc, component, DI và mẫu thiết kế |
| Khả năng kiểm chứng | Quy tắc BR01–BR10; TC01–TC18; tiêu chí nghiệm thu |

<!-- page -->
# TÀI LIỆU THAM KHẢO

[1] Tài liệu môn Kiến trúc và Thiết kế phần mềm, B1.pdf, thư mục môn học. Nội dung kiến trúc tổng thể và các thành phần hệ thống.

[2] Tài liệu môn Kiến trúc và Thiết kế phần mềm, B2.pdf, thư mục môn học. Nội dung thiết kế thành phần và tương tác.

[3] Tài liệu môn Kiến trúc và Thiết kế phần mềm, B3.1.pdf, thư mục môn học. Nội dung mẫu thiết kế, DI và IoC.

[4] Nguyễn Đức Anh, K24DTCN115_Nguyễn Đức Anh_Bài 1.docx. Bài tập Thiết kế kiến trúc tổng thể, Hotel Booking System.

[5] Nguyễn Đức Anh, K24DTCN115_Nguyễn Đức Anh_Bài 2.docx. Bài tập Thiết kế thành phần, Hotel Booking System.

[6] Nguyễn Đức Anh, K24DTCN115_Nguyễn Đức Anh_Bài 3.docx. Bài tập Áp dụng Design Pattern.

[7] Đề kiểm tra giữa kỳ số 1 – Kiến trúc và Thiết kế phần mềm.pdf. Nguồn tham khảo cách đặt yêu cầu học phần; không dùng thay cho đề cuối kỳ.

[8] Spring Framework, Dependency Injection. https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html

[9] Spring Framework, Declarative Transaction Management. https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html

[10] React, Thinking in React. https://react.dev/learn/thinking-in-react

[11] MySQL Reference Manual, InnoDB Locking Reads. https://dev.mysql.com/doc/refman/8.4/en/innodb-locking-reads.html

[12] Spring Security, Cross Site Request Forgery (CSRF). https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html

Ngày tra cứu tài liệu trực tuyến: 17/11/2026. Các lựa chọn về quy mô gara, thời lượng ô lịch và thời hạn đổi/hủy là giả định riêng của đề tài. Tài liệu kỹ thuật được dùng để đối chiếu cơ chế, không thay thế yêu cầu học phần.
