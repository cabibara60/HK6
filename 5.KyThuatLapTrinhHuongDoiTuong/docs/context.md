# SportHub — Context bàn giao

Cập nhật **2026-11-03**. Project **hk6**; thành phần **SportHub / KyThuatLapTrinhHuongDoiTuong**; môi trường Windows local.

## Trạng thái thực tế

**Đã triển khai backend/frontend MVP**, không còn chỉ có tài liệu thiết kế. Có schema Flyway, session/CSRF, nghiệp vụ đặt sân/dụng cụ, quản trị, thu CASH và dashboard. Backend Java 21 + Spring Boot + Spring Data JPA, build Gradle; frontend React/TypeScript/Vite.

Build backend/frontend và kiểm tra API trên PostgreSQL riêng đã đạt. Docker runtime và visual/browser QA chưa chạy do thiếu công cụ; không suy tất cả tiêu chí nghiệm thu đã đạt.

## Quyết định mới nhất của người dùng

- Bắt đầu code, chia backend và frontend; bài cá nhân, **keep it simple**.
- **Spring Data JPA**: người dùng bác đề xuất đổi JDBC; không tự đổi lại.
- **Gradle**, có wrapper; Maven đã bỏ khỏi source/config.
- **Một Dockerfile ở gốc**, build React và nhúng vào Spring Boot. Một compose.yaml cho app + PostgreSQL; không Nginx/container frontend riêng.
- Localhost: cấu hình DB/port/demo **trực tiếp trong application.yml**. Compose chứa giá trị trực tiếp; đã bỏ .env.example.
- **Cấu hình gửi email để sau**. Email tài khoản chỉ là tên đăng nhập; không SMTP/email notification.
- Chỉ giữ comment ngắn về pattern ngay trong code để người dùng tự giải thích. Không cần ghi chú SOLID; đã bỏ tài liệu pattern riêng theo yêu cầu mới nhất.
- Quyết định trước giữ nguyên: bài cá nhân, Java/PostgreSQL, frontend/Docker, hoãn VNPay. Chưa có rubric giảng viên hoặc hạn nộp.

## Tài liệu cần đọc

| File | Vai trò |
|---|---|
| [DE_XUAT_DU_AN.md](DE_XUAT_DU_AN.md) | Yêu cầu nghiệp vụ/checklist; cấu hình cũ nhường ưu tiên cho quyết định mới ở trên |
| [THIET_KE_CODE.md](THIET_KE_CODE.md) | Thiết kế ban đầu và khác biệt khi triển khai |
| [application.yml](../app_backend/src/main/resources/application.yml) | Cấu hình local hiện hành |
| [Dockerfile](../Dockerfile), [compose.yaml](../compose.yaml) | Đóng gói chung; chưa chạy Docker runtime |

DOCX đăng ký đề tài giữ nguyên. Kiểm tra Git/source hiện tại thay vì suy từ context cũ.

## Bản đồ code

- backend/src/main/java/vn/edu/sporthub: auth/user, court, equipment, booking, payment, dashboard, config/common.
- DTO dùng record; entity đóng gói trạng thái; repository Spring Data JPA. Không interface service chỉ có một implementation.
- BookingService xử lý transaction/khóa; BookingQueryService xử lý đọc/phân trang; BookingPolicy chứa chính sách thời gian.
- CatalogService gộp danh mục sân/dụng cụ/closure để ít lớp. CatalogInput là DTO riêng, service không phụ thuộc controller.
- PaymentService thu CASH; DashboardService tính tổng hợp. Controller không tự xử lý nghiệp vụ.
- Booking.confirm là static factory idiom, **không** GoF Factory Method. Enum trạng thái **không** GoF State.
- Frontend: `App.tsx` khai báo route và quản lý phiên qua `session.ts`. Các màn hình nằm trong `pages/`; component riêng cho đặt sân và quản trị nằm cạnh trang sử dụng chúng. `components/` chứa thông báo và bảng đơn dùng chung; `api.ts` xử lý fetch, CSRF và định dạng dữ liệu.
- Docker copy frontend/dist vào static resources. Local dùng bootJar -PwithFrontend sau npm run build để đóng gói cùng kiểu.
- Không có automated test suite theo hướng dẫn người dùng.

## Bất biến quan trọng

- Khóa **sân → dụng cụ tăng ID → booking**; thu tiền chỉ khóa booking, không quay lại khóa sân.
- Khả dụng theo lịch khác tồn vật lý. Dụng cụ đã giao chưa trả chặn giao tiếp dù quá giờ; nhận sân/giao toàn bộ cùng transaction.
- Đơn chưa CANCELLED có endsAt > now còn phân bổ hiệu lực, kể cả đã bắt đầu chưa check-in.
- UNIQUE(customer_id, request_key), fingerprint payload chuẩn hóa; unique conflict phải rollback trước khi đọc trong transaction mới.
- Snapshot tên/giá, tổng tiền do server tính; không nhận giá/amount thu tùy ý từ client.
- CASH chỉ ghi mới khi CHECKED_IN; payment_records.booking_id UNIQUE; complete cần đã thu và trả đủ.
- Booking status, payment status và lượng giao/trả độc lập; không endpoint sửa status chung.
- BigDecimal/NUMERIC(14,0); JSON tiền/Long ID dạng chuỗi. Instant/TIMESTAMPTZ, Asia/Ho_Chi_Minh, khoảng [start,end).
- Quyền chủ đơn/role ở server; session HttpOnly, CSRF khi ghi; không trả entity/passwordHash.
- Availability đọc dữ liệu theo ngày; danh sách booking lấy payment cho cả trang, tránh N+1.

## Kiểm chứng và bước tiếp theo

- Gradle bootJar, npm run build và bootJar -PwithFrontend đã thành công.
- PostgreSQL 17.11 riêng: migration/schema validation; 51 bước HTTP/runtime đạt, gồm cạnh tranh sân/tồn, replay, phân quyền, snapshot, giao/trả/thu/complete.
- JAR trả index React cho route SPA. Đây không phải visual/browser QA.
- Cấu hình local trực tiếp đã được build/khởi động lại trên DB mới; tài khoản demo mặc định hoạt động, seed đủ bốn trạng thái và không tạo trùng sau restart. Rental item null và mật khẩu quá 72 byte UTF-8 đều trả lỗi validation.
- Cần chạy Docker/Compose thật và kiểm tra UI desktop/mobile khi có công cụ. Chưa load test, execution plan hoặc bao phủ mọi mốc thời gian.
- Chưa có SMTP/VNPay/đổi lịch/trả từng phần/hoàn tiền; không tự mở rộng.
- Tiếp tục từ context và source; cập nhật bằng bằng chứng thực tế. README/KIEM_CHUNG đã được người dùng xóa trong phiên; không tự tạo lại.

## Chạy nhanh

Local: chuẩn bị PostgreSQL theo application.yml; backend dùng JDK 21 và chạy `gradlew.bat bootRun`; frontend dùng Node.js 24, `npm ci` rồi `npm run dev`. Vite mở cổng 5173 và proxy API sang 8080.

Đóng gói: build frontend bằng `npm run build`, sau đó backend chạy `gradlew.bat bootJar -PwithFrontend`. Artifact ở backend/build/libs/sporthub.jar. Docker dùng `docker compose up --build` tại gốc, mở cổng 8088. Không cần .env; email/SMTP để sau.

Bản kiểm chứng gộp đang được phục vụ tại localhost:8080 với PostgreSQL tạm riêng ở cổng 55432; không sửa cấu hình local mặc định 5432 để chạy kiểm chứng. Kiểm tra process còn chạy khi tiếp tục, không mặc định URL này luôn có sẵn.

## Quy tắc làm việc

Tự làm; không sub-agent trừ khi người dùng yêu cầu. Không tự dọn cache hoặc commit/push. Không chạm môn khác/DOCX. Theo project-coding-workflow, giữ diff nhỏ, nêu lựa chọn/đánh đổi trước khi đổi nghiệp vụ/transaction. Chỉ thêm test khi được yêu cầu; vẫn build và kiểm chứng thực tế.

Git trong phiên có file được stage từ bên ngoài tác vụ; agent không chạy git add/commit/reset. Một số thay đổi cuối nằm ngoài index. Khi commit cần tự xem cả staged và working-tree diff, không mặc định index đã chứa bản mới nhất.

Recall/save memory với project hk6 + SportHub + môi trường. Fact về môn SQA khác không áp dụng. Không lưu credential, không dùng đường dẫn tuyệt đối làm project slug, không gán agentId cho finding dùng chung.
