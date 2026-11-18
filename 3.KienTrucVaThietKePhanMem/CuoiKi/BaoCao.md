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
# MỞ ĐẦU

## Lý do chọn đề tài

Khi nhận hẹn sửa xe qua điện thoại, lễ tân cần biết cả thời lượng dịch vụ lẫn khoang còn trống. Hai khách có thể cùng được báo còn chỗ nếu lễ tân chỉ nhìn giờ bắt đầu. Chẳng hạn, xe bảo dưỡng từ 09:00 đến 10:30 vẫn chiếm khoang lúc 10:00. Đề tài lấy việc giữ đủ thời gian cho một lượt sửa làm bài toán trung tâm.

## Mục tiêu và phạm vi

Nhóm xây dựng ứng dụng web cho một gara. Khách đăng ký xe, chọn dịch vụ, đặt giờ và theo dõi lịch. Lễ tân điều phối khoang và người sửa. Kỹ thuật viên ghi kết quả, quản trị viên điều chỉnh danh mục và xem thống kê. Phạm vi kết thúc khi bàn giao xe. Thanh toán trực tuyến, nhập xuất phụ tùng và điều phối nhiều chi nhánh nằm ngoài đề tài.

## Phân công báo cáo

| Thành viên | Tỷ lệ dự kiến | Nội dung phụ trách và minh chứng |
| --- | --- | --- |
| Nguyễn Đức Anh · K24DTCN115 | 40% | Chủ trì kiến trúc BE, giao dịch giữ chỗ, lựa chọn mẫu, tích hợp dữ liệu và Docker. Tổng hợp báo cáo và giải thích luồng đặt lịch khi bảo vệ. |
| Thành viên 2 | 20% | Đặc tả tác nhân, quyền sở hữu xe, mô hình dữ liệu và ca sử dụng. |
| Thành viên 3 | 20% | Thiết kế React, màn hình đặt lịch và chi tiết lịch trên máy tính, điện thoại. |
| Thành viên 4 | 20% | Điều phối, quản trị, thống kê, tổ chức kiểm thử và chuẩn bị minh chứng demo. |

Tỷ lệ dùng để phân công khối lượng của nhóm bốn người. Hồ sơ hiện có xác định họ tên và mã sinh viên của Nguyễn Đức Anh.

<!-- page -->
# CHƯƠNG 1. ĐẶC TẢ BÀI TOÁN VÀ YÊU CẦU HỆ THỐNG

## 1.1. Bài toán điều phối tại gara

Mỗi lịch gắn với một khách, một xe, một khoang và ít nhất một dịch vụ. Khoang được giữ ngay khi khách gửi yêu cầu thành công. Gara có thể xác nhận và phân công người sửa sau. Tách hai thời điểm này giúp lễ tân tiếp nhận lịch ngay cả khi chưa quyết định kỹ thuật viên phụ trách.

| Tác nhân | Thao tác trong phạm vi quyền | Kết quả cần đạt |
| --- | --- | --- |
| Khách hàng | Quản lý xe cá nhân, chọn dịch vụ, đặt, đổi hoặc hủy lịch | Biết giờ bắt đầu, giờ kết thúc, chi phí dự kiến và tiến độ của xe mình. |
| Lễ tân | Tạo lịch cho khách, xác nhận, tiếp nhận, phân công và bàn giao | Không phân cùng xe, khoang hoặc kỹ thuật viên cho hai lịch chồng giờ. |
| Kỹ thuật viên | Xem lịch được giao, bắt đầu sửa và ghi kết quả | Lễ tân biết khi nào xe sẵn sàng bàn giao. |
| Quản trị viên | Điều phối, thay đổi giá, mở hoặc tạm ngưng khoang, quản lý quyền | Thay đổi danh mục chỉ ảnh hưởng đến lịch phù hợp. Giá đã ghi trên lịch cũ được giữ nguyên. |

## 1.2. Yêu cầu và tiêu chí chấp nhận

| Mã | Yêu cầu | Tình huống chấp nhận |
| --- | --- | --- |
| YC01 | Khách chỉ thao tác trên xe và lịch của mình | Khách B biết mã lịch của A vẫn không đọc được chi tiết. |
| YC02 | Tính giờ kết thúc từ tổng thời lượng dịch vụ | Dịch vụ 90 phút bắt đầu 09:00 giữ chỗ đến 10:30. |
| YC03 | Tạo lịch nhất quán khi có yêu cầu đồng thời | Hai yêu cầu tranh khoang cuối chỉ có một yêu cầu giữ được khoang. |
| YC04 | Cho phép khách đổi, hủy trước hạn | Đổi đúng mốc hai giờ được chấp nhận. Qua mốc đó, khách liên hệ lễ tân. |
| YC05 | Theo dõi tiến độ và người phụ trách | Chỉ kỹ thuật viên được giao mới có thể bắt đầu công việc. |
| YC06 | Truy được lịch sử và giá đã hẹn | Đổi bảng giá sau khi đặt không làm đổi giá trên chi tiết lịch. |

<!-- page -->
## 1.3. Quy tắc thời gian và xử lý ngoại lệ

Gara nhận xe từ 08:00 đến 12:00 và từ 13:00 đến 17:00 theo giờ Việt Nam. Hệ thống chia ngày thành các ô 30 phút. Một lượt sửa chiếm khoảng từ lúc bắt đầu đến ngay trước lúc kết thúc. Vì vậy lượt 09:00–10:00 và lượt 10:00–10:30 có thể dùng liên tiếp cùng khoang. Lượt 11:30–13:00 không hợp lệ vì đi qua giờ nghỉ.

Khách có thể chọn ngày trong 30 ngày tới và phải đặt trước ít nhất hai giờ. Lễ tân có thể nhận lịch từ thời điểm hiện tại nếu còn tài nguyên. Tại 08:00, cùng một gara đang trống, khách thấy giờ đầu tiên là 10:00 còn lễ tân có thể chọn 08:00. Kiểm thử ở chương 5 kiểm tra chính sự khác biệt này.

## 1.4. Đặc tả ca sử dụng đặt và đổi lịch

| Thành phần | Đặt lịch | Đổi lịch |
| --- | --- | --- |
| Tiền điều kiện | Có phiên hợp lệ, xe thuộc khách, dịch vụ đang hoạt động. | Có quyền trên lịch, lịch đang chờ hoặc đã xác nhận, còn thời hạn đổi theo vai trò. |
| Luồng chính | Chọn xe, dịch vụ, ngày và giờ. BE kiểm tra lại điều kiện, giữ đủ ô và trả mã lịch. | Chọn giờ mới. BE kiểm tra phiên bản, thay dải ô, đưa lịch về chờ xác nhận và bỏ phân công cũ. |
| Ngoại lệ | Khi người khác vừa giữ khoang cuối, FE báo xung đột để người dùng chọn giờ mới. | Nếu không còn khoang phù hợp, giao dịch quay lui và lịch cũ vẫn còn hiệu lực. |
| Hậu điều kiện | Lịch, giá chụp tại lúc đặt, các ô và sự kiện tạo lịch được ghi cùng nhau. | Lịch sử ghi nhận người đổi và lý do. Hai màn hình đang mở không thể âm thầm ghi đè nhau. |

Màn hình báo còn giờ trống chỉ phản ánh thời điểm tra cứu. Điều kiện nghiệm thu là kết quả sau khi BE xác nhận giao dịch. Thông báo “đã đặt lịch” chỉ xuất hiện sau khi API trả về mã lịch.

<!-- page -->
# CHƯƠNG 2. THIẾT KẾ KIẾN TRÚC PHẦN MỀM

## 2.1. Ranh giới giữa FE, BE và cơ sở dữ liệu

Nhóm chọn một ứng dụng Spring Boot chia theo chức năng. Một lần đặt lịch phải cập nhật lịch hẹn, ô thời gian, dịch vụ và lịch sử cùng lúc. Giữ các module trong cùng một tiến trình cho phép dùng một giao dịch database. Việc triển khai và trình diễn chỉ cần bản build FE và một ứng dụng Java.

![Hình 2.1. Đường đi của yêu cầu và vị trí schema của gara](assets/final_arch.png)

Trình duyệt gửi yêu cầu cùng origin đến Nginx. Nginx phục vụ các tệp React và chuyển các đường dẫn /api/ cho Spring Boot. Khi phát triển, Vite đảm nhiệm phần chuyển tiếp. BE là nơi quyết định quyền truy cập, giờ hợp lệ và tài nguyên còn trống. FE có thể chặn nút gửi khi thiếu thông tin, nhưng BE vẫn kiểm tra mọi đầu vào nhận được.

## 2.2. Tổ chức mã và hợp đồng giữa các tầng

| Thành phần | Trách nhiệm và hợp đồng |
| --- | --- |
| Booking.tsx, Appointments.tsx, Admin.tsx | Thu thập yêu cầu, hiển thị giờ Việt Nam, thông báo xung đột và nạp lại chi tiết. |
| AppointmentController | Nhận DTO đã kiểm tra, lấy người dùng từ phiên, gọi dịch vụ và trả JSON. |
| AppointmentService | Áp quyền, quy tắc thời gian, kiểm tra phiên bản và thiết lập ranh giới giao dịch. |
| AppointmentRepository | Thực thi câu lệnh qua JdbcTemplate, giữ hoặc giải phóng ô và ánh xạ kết quả sang đối tượng Java. |
| auth, vehicle, catalog, admin | Cung cấp danh tính, quyền sở hữu xe, danh mục dịch vụ và thao tác quản trị. |

<!-- page -->
## 2.3. Dữ liệu của hai bài trên cùng PostgreSQL

BE môn Kỹ thuật lập trình hướng đối tượng sử dụng database postgres trên Supabase với schema sporthub. Gara dùng cùng database và có schema riêng garage_booking. Ranh giới này cho phép các bài có bảng cùng tên mà vẫn thuộc các không gian khác nhau. Lịch sử migration của gara thuộc schema gara. Ứng dụng không có quan hệ khóa ngoại hay truy vấn nghiệp vụ sang sporthub.

| Nhóm bảng trong garage_booking | Quan hệ và ràng buộc có ý nghĩa nghiệp vụ |
| --- | --- |
| app_user, vehicle | Mỗi xe có chủ sở hữu. BE tra quan hệ này trước khi nhận yêu cầu đặt lịch. |
| service_item, bay | Danh mục giá, thời lượng và khoang đang cho phép nhận lịch. |
| appointment, appointment_service | Một lịch có nhiều dòng dịch vụ. Mỗi dòng giữ tên, giá và thời lượng tại thời điểm đặt. |
| bay_slot, technician_slot | Các cặp khoang–giờ, xe–giờ và kỹ thuật viên–giờ phải duy nhất trong từng bảng tương ứng. |
| scheduling_lock, idempotency_record, appointment_history | Điều phối giao dịch, nhận diện gửi lặp và lưu diễn biến của lịch. |

Schema tách tên đối tượng. Việc kiểm soát tài khoản nào đọc hoặc sửa được schema nào còn phụ thuộc quyền PostgreSQL. Trình duyệt không cầm thông tin kết nối database. Nhóm không đưa mật khẩu của BE môn 5 vào báo cáo.

## 2.4. API và bảo vệ dữ liệu khách hàng

| Lời gọi tiêu biểu | Dữ liệu và quyết định của máy chủ |
| --- | --- |
| GET /api/v1/availability | Ngày và danh sách dịch vụ. API trả các khoảng còn khoang phù hợp với vai trò hiện tại. |
| POST /api/v1/appointments | Xe, dịch vụ, thời điểm bắt đầu, ghi chú và Idempotency-Key. Server tính tiền từ danh mục và kiểm tra chủ xe. |
| PATCH /api/v1/appointments/{id}/reschedule | Giờ mới và expectedVersion. Phiên bản cũ dẫn tới phản hồi xung đột. |
| POST /api/v1/staff/appointments/{id}/transitions | Trạng thái đích, phiên bản và ghi chú. BE kiểm tra người thực hiện và cạnh chuyển hợp lệ. |

Đăng nhập dùng cookie phiên HttpOnly. FE lấy CSRF token cho các yêu cầu ghi. Đăng ký chỉ tạo vai trò khách. Khi đọc chi tiết theo mã lịch, BE kiểm tra cả quyền của người dùng đối với bản ghi, kể cả khi URL hợp lệ.

<!-- page -->
# CHƯƠNG 3. THIẾT KẾ HỆ THỐNG BẰNG UML

## 3.1. Biểu đồ ca sử dụng

![Hình 3.1. Tác nhân và các ca sử dụng của gara](assets/01_usecase.png)

Khách hàng khởi tạo lượt hẹn, lễ tân quyết định tiếp nhận còn kỹ thuật viên cập nhật kết quả sửa. Ba vai trò đều xem lịch nhưng phạm vi bản ghi khác nhau. Khách xem xe của mình, kỹ thuật viên xem việc được giao, lễ tân xem lịch điều phối. Quyền xem toàn bộ lịch không suy ra quyền bắt đầu một việc thay cho kỹ thuật viên.

## 3.2. Biểu đồ lớp của chức năng đặt lịch

![Hình 3.2. Quan hệ phụ thuộc trong module appointment](assets/final_class.png)

AppointmentService nhận repository qua constructor. Controller biết kết quả tạo là mới hay gửi lại để chọn mã HTTP 201 hoặc 200. Đối tượng Appointment biểu diễn lịch đã lưu. Dữ liệu đầu vào chỉ gồm các trường người gửi được phép cung cấp. Cách tách DTO ngăn người gửi tự khai giá, khoang hoặc trạng thái ban đầu.

<!-- page -->
## 3.3. Biểu đồ tuần tự tạo lịch

![Hình 3.3. Trình tự ghi một lịch mới thành công](assets/final_seq.png)

Trước khi tạo, FE sinh khóa cho yêu cầu. BE khóa hàng điều phối trong giao dịch, tìm khóa đã dùng, kiểm tra xe và dịch vụ rồi chọn khoang còn đủ chỗ. Với dịch vụ 90 phút, phải giữ đủ ba ô liên tiếp. Nếu một thao tác ghi thất bại, giao dịch không để lại lịch thiếu ô hoặc có giá mà thiếu dịch vụ.

Nếu mất phản hồi sau khi server đã ghi xong, FE có thể gửi lại cùng nội dung và khóa. BE tra khóa theo người thao tác và trả lịch đã tạo. Cùng khóa nhưng khác nội dung sẽ trả xung đột. Khóa này xử lý gửi lặp khi tạo. Khi sửa một lịch có sẵn, expectedVersion giải quyết tình huống khác là hai người cùng chỉnh một phiên bản.

## 3.4. Biểu đồ trạng thái lịch hẹn

![Hình 3.4. Vòng đời lịch từ lúc giữ chỗ đến lúc bàn giao](assets/05_states.png)

PENDING đã chiếm khoang. Sau khi xác nhận, lễ tân có thể phân công và tiếp nhận xe. Kỹ thuật viên bắt đầu sửa trong khoảng đã giữ chỗ, ghi kết quả để chuyển sang READY. Lễ tân hoàn tất bàn giao. Nhánh từ chối, hủy hoặc vắng mặt kết thúc lượt hẹn và giải phóng tài nguyên. Khi đổi giờ thành công, lịch đang chờ hoặc đã xác nhận trở lại PENDING để lễ tân điều phối lại.

<!-- page -->
# CHƯƠNG 4. ÁP DỤNG MẪU THIẾT KẾ

## 4.1. Strategy trong xác thực mật khẩu

Bài toán đăng nhập cần kiểm tra mật khẩu người dùng gửi với chuỗi băm đã lưu. Trong SecurityConfig, dependency được khai báo bằng giao diện PasswordEncoder. Bean cụ thể là BCryptPasswordEncoder. DaoAuthenticationProvider nhận bộ mã hóa qua setPasswordEncoder. Như vậy phần xác thực sử dụng một chiến lược có thể thay thế qua cấu hình.

| Vai trò trong Strategy | Thành phần thực tế | Lý do tách |
| --- | --- | --- |
| Giao diện chiến lược | PasswordEncoder | Quy định thao tác băm và so khớp mật khẩu. |
| Chiến lược cụ thể | BCryptPasswordEncoder | Chứa thuật toán và cách kiểm tra chuỗi băm BCrypt. |
| Thành phần sử dụng | DaoAuthenticationProvider | Kiểm tra tài khoản qua chiến lược được cấu hình. |

Nếu đổi thuật toán sau này, nhóm cần xử lý các chuỗi đã băm bằng thuật toán cũ. Khả năng thay bean chỉ tách phụ thuộc trong mã, không tự chuyển đổi dữ liệu người dùng.

## 4.2. Builder trong cấu hình bảo mật

SecurityConfig thiết lập quyền theo nhóm URL, phiên đăng nhập, xử lý lỗi và CSRF trên đối tượng HttpSecurity. Lệnh http.build() tạo SecurityFilterChain từ cấu hình vừa mô tả. Builder thuộc Spring Security. Phần nhóm viết là cách lắp các quy tắc của gara vào builder đó. Có thể kiểm tra tác dụng bằng hai yêu cầu cùng gửi thành công ở tầng HTTP nhưng có kết quả khác theo danh tính, chẳng hạn khách đọc xe cá nhân và khách gọi API quản trị.

## 4.3. Template Method và callback khi truy cập dữ liệu

JdbcTemplate đảm nhiệm trình tự mở statement, chạy SQL, duyệt kết quả và đóng tài nguyên. AppointmentRepository cung cấp SQL cùng hàm ánh xạ ResultSet thành Appointment. Cách dùng template kết hợp callback giữ phần xử lý JDBC lặp lại trong thư viện. Phần còn thay đổi theo truy vấn nằm ở repository. Nhờ vậy khi thêm thuộc tính trên lịch, người bảo trì biết cần kiểm tra truy vấn và hàm ánh xạ ở đâu.

Dependency Injection giúp kết nối các thành phần trên. Spring tạo bean và truyền dependency qua constructor. AppointmentService dùng được đồng hồ Clock cố định trong kiểm thử để phân biệt chính xác “còn hai giờ” với “trễ một giây”. Việc service dùng chung một bean không thay thế khóa dữ liệu khi nhiều request tranh cùng khoang.

<!-- page -->
# CHƯƠNG 5. CÀI ĐẶT, KIỂM THỬ VÀ DEMO

## 5.1. Môi trường cài đặt

BE dùng Java 21, Spring Boot, Spring Security và JDBC. Flyway quản lý thay đổi cấu trúc dữ liệu. FE dùng React, TypeScript và Vite. Hai Dockerfile đóng gói BE và FE. Bản triển khai dùng PostgreSQL của môn 5, trong khi profile demo dùng H2 trong bộ nhớ để có thể trình diễn tại lớp mà không phụ thuộc mạng.

Quy trình tạo lịch bắt đầu ở màn hình đặt hẹn. Khi khách chọn dịch vụ, FE lấy các khoảng trống từ API. Sau khi chọn giờ, FE hiển thị chi phí dự kiến và tổng thời lượng. BE tính lại hai giá trị từ danh mục tại lúc ghi. Khi giá được sửa trong quản trị, chi tiết lịch cũ vẫn hiển thị giá snapshot.

![Hình 5.1. Màn hình đặt lịch chạy trên trình duyệt với dữ liệu demo](source/docs/screenshots/booking.png)

## 5.2. Tổ chức kiểm thử

Bộ kiểm thử Spring chạy qua service và MockMvc. Các ca tranh tài nguyên dùng giao dịch riêng. Ngoài các ca của backend, nhóm chạy kiểm thử thời gian của FE, kiểm tra TypeScript và chạy một kịch bản HTTP xuyên qua cổng frontend. Phụ lục B ghi cách tái hiện và điều kiện để đọc đúng kết quả.

<!-- page -->
## 5.3. Kết quả và minh chứng

| Tình huống | Kết quả đã ghi nhận trong bản demo |
| --- | --- |
| Hai yêu cầu giữ khoang cuối | Chỉ một giao dịch thành công. Xe cũng không thể chiếm hai khoang đồng thời. |
| Đổi lịch sang khung đã kín | API trả lỗi. Khoang cũ và lịch cũ vẫn còn sau rollback. |
| Gửi lại cùng khóa, cập nhật từ phiên bản cũ | Yêu cầu lặp trả lại lịch cũ. Sửa với phiên bản đã cũ bị từ chối. |
| Khách khác đọc lịch hoặc tự cấp role khi đăng ký | BE từ chối yêu cầu. Phân quyền có hiệu lực cả khi gọi trực tiếp HTTP. |
| Lễ tân và khách tra giờ trống tại 08:00 | Sau sửa lỗi, lễ tân thấy ô 08:00, khách thấy ô đầu tiên lúc 10:00. |
| Giao diện và smoke test | Hai kiểm thử FE đạt, TypeScript và Vite build thành công. Kịch bản HTTP qua Vite hoàn tất đăng ký, đặt, xác nhận, phân công và hủy. |

Bộ demo H2 ghi nhận 15 ca backend đạt. Ảnh dưới đây ghi nhận màn hình sau khi người dùng chọn xe, dịch vụ và giờ rồi gửi lịch thật qua giao diện. Mã lịch và thời điểm trong ảnh thuộc phiên thử đó. Kết quả kiểm thử trên cấu hình dữ liệu đích được ghi riêng ở phụ lục B.

![Hình 5.2. Chi tiết lịch đã tạo, gồm trạng thái, khoang, giá và lịch sử](source/docs/screenshots/appointment-desktop.png)

<!-- page -->
## 5.4. Kịch bản bảo vệ và demo

| Bước | Người thao tác | Kết quả quan sát được |
| --- | --- | --- |
| 1 | Khách đăng nhập, chọn xe, chọn dịch vụ kiểm tra tổng quát và một giờ ngày mai. | Đọc được giá, thời lượng và giờ kết thúc trước khi gửi. |
| 2 | Khách xác nhận rồi mở chi tiết. | Một mã lịch mới xuất hiện ở trạng thái chờ xác nhận. |
| 3 | Lễ tân xác nhận và phân công kỹ thuật viên. | Tài khoản kỹ thuật viên xem được đúng lịch vừa giao. |
| 4 | Quản trị viên chỉnh giá dịch vụ trong môi trường demo. | Danh mục có giá mới. Chi tiết lịch ở bước 2 giữ giá đã ghi. |
| 5 | Khách hủy lịch trước hạn hoặc lễ tân tiếp tục quy trình sửa. | Nhánh hủy giải phóng ô. Với nhánh sửa, giao diện lưu người cập nhật và kết quả trước khi bàn giao. |

Để trình bày ngay tại lớp, nhóm có thể chọn nhánh hủy với lịch ngày mai. Nhánh bắt đầu sửa yêu cầu thời gian hiện tại nằm trong khung được giao. Kiểm thử dùng Clock cố định cho phép minh họa điều kiện này kể cả khi buổi bảo vệ diễn ra ngoài giờ làm việc của gara.

## 5.5. Đánh giá kết quả

Hai lỗi có ảnh hưởng trực tiếp tới người dùng đã được phát hiện trong quá trình làm bài. Thứ nhất, driver thử nghiệm trả nhiều cột do server sinh khi tạo bản ghi. Repository đã yêu cầu đích danh cột id để lấy đúng khóa mới. Thứ hai, màn hình lễ tân từng mất các ô gần giờ hiện tại do API tra cứu áp luôn quy tắc hai giờ của khách. Ca hồi quy hiện kiểm tra cả hai vai trò trên cùng một thời điểm.

Một hàng khóa chung giúp giải thích và kiểm tra thứ tự cập nhật tài nguyên ở quy mô bốn khoang. Đổi lại, hai thao tác trên hai xe khác nhau cũng có thể phải chờ nhau. Nhóm chưa đo thông lượng trên dữ liệu vận hành nên chưa đưa ra giới hạn số lượt hẹn mỗi giây.

<!-- page -->
# KẾT LUẬN

Đề tài hiện thực một lượt đặt hẹn từ lúc khách chọn xe đến khi gara xác nhận, điều phối và bàn giao. Điều khó nhất là giữ chỗ nhất quán khi màn hình của khách và lễ tân có thể cùng hiển thị một giờ còn trống. Nhóm giải quyết bằng giao dịch ở BE, kiểm tra quyền sở hữu và ràng buộc duy nhất ở từng ô thời gian. Ở phía khách, một lần gửi lại vì mạng chậm vẫn dẫn đến cùng một mã lịch.

Kết quả demo và các ca hồi quy cho thấy những quy tắc có thể kiểm tra trực tiếp, như giá của lịch cũ sau khi sửa danh mục, giờ đặt sớm nhất theo vai trò và việc khôi phục lịch cũ nếu đổi giờ thất bại. Việc đặt dữ liệu trong schema riêng giúp hai bài tập cùng sử dụng một database PostgreSQL mà vẫn có mô hình nghiệp vụ và lịch sử migration độc lập.

Nếu tiếp tục phát triển cho gara thực tế, nhóm cần khảo sát lịch nghỉ và thời lượng sửa theo từng loại xe. Hai yếu tố này thay đổi cách tính giờ trống. Một bước khác là đo thời gian chờ khóa trong giờ cao điểm trước khi quyết định có cần chia nhỏ khóa theo ngày hay khoang.

<!-- page -->
# TÀI LIỆU THAM KHẢO

[1] Khung_bao_cao.pdf, mục 2 “Cấu trúc báo cáo đề nghị”. Tài liệu học phần Kiến trúc và Thiết kế phần mềm.

[2] Tài liệu và bài thực hành Bài 1, Bài 2, Bài 3 của học phần Kiến trúc và Thiết kế phần mềm. Tham khảo cách mô tả tác nhân, kiến trúc thành phần, sơ đồ lớp và mẫu thiết kế.

[3] Nhóm thực hiện, mã nguồn Hệ thống đặt lịch sửa chữa xe. Các thành phần dùng để đối chiếu chương 2–4 nằm trong source/backend/src/main/java/vn/edu/ptit/garage và source/frontend/src.

[4] Nhóm thực hiện, kịch bản demo, kết quả kiểm thử và ảnh giao diện trong source/docs, source/scripts và source/backend/src/test. Chương 5 sử dụng các minh chứng này.

[5] BE môn Kỹ thuật lập trình hướng đối tượng, app_backend/src/main/resources/application.yml. Đối chiếu engine PostgreSQL, database postgres và schema sporthub khi thiết kế triển khai chung.

[6] Spring Security, Password Storage. https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html

[7] Spring Framework, JDBC Core. https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html

[8] PostgreSQL, Schemas. https://www.postgresql.org/docs/current/ddl-schemas.html

<!-- page -->
# PHỤ LỤC

## A. Đối chiếu yêu cầu và minh chứng

| Yêu cầu | Vị trí thiết kế | Minh chứng đối chiếu |
| --- | --- | --- |
| YC01 · Phạm vi truy cập | 2.4, 3.1 | Kiểm thử khách khác chủ, đăng ký không cho chọn role, smoke test HTTP. |
| YC02 · Tính khoảng sửa | 1.3, 2.3 | Kiểm thử dịch vụ trùng, dịch vụ ngưng cung cấp và khung vượt giờ trưa. |
| YC03 · Chống đặt trùng | 2.3, 3.3 | Hai giao dịch tranh khoang cuối và kiểm thử một xe trùng nhiều khoang. |
| YC04 · Đổi, hủy | 1.4, 3.4 | Ca đúng hạn hai giờ, trễ một giây, hủy trả ô và rollback đổi lịch. |
| YC05 · Tiến độ | 3.4 | Kiểm thử phân kỹ thuật viên và chuyển trạng thái theo người được giao. |
| YC06 · Lịch sử và giá | 2.3, 5.3 | Ca sửa bảng giá và ảnh chi tiết lịch tại hình 5.2. |

## B. Điều kiện tái hiện

Mở thư mục source để xem hướng dẫn chạy. Khi dùng H2, khởi động BE với profile demo, chạy FE bằng npm run dev và đăng nhập tài khoản khách mẫu. Dữ liệu trong bộ nhớ bắt đầu lại khi khởi động BE. Tài khoản và mật khẩu dùng cho buổi demo được mô tả trong README của source.

Để kiểm tra lại backend, chạy mvn verify trong source/backend. Với frontend, chạy npm ci, npm test rồi npm run build trong source/frontend. Khi FE và BE đã chạy ở chế độ demo, chạy python scripts/smoke_test.py với --base-url trỏ vào cổng FE. Script tạo dữ liệu kiểm thử nên dùng môi trường demo.

Trên database postgres dùng chung với SportHub, Flyway đã áp dụng V1 trong schema garage_booking trên PostgreSQL 17.11. Schema này có 11 bảng nghiệp vụ và bảng flyway_schema_history. BE trả HTTP 200 (UP) cho health check, cấp CSRF thành công và trả HTTP 401 khi người dùng đọc lịch mà chưa đăng nhập. Các thao tác tạo lịch và ảnh giao diện trong chương 5 được thực hiện trên H2.

Để chạy bằng Docker trên Windows, mở PowerShell trong source, nạp cấu hình bằng . ./scripts/Use-SportHubDb.ps1 rồi chạy docker compose up --build. Truy cập http://localhost:8089 cho gara. SportHub dùng cổng 8088. Compose gồm FE/Nginx và BE. Máy kiểm tra thiếu Docker daemon, nên 15 ca PostgreSQL Testcontainers bị bỏ qua và bước chạy hai container cùng nhau còn chờ xác nhận.
