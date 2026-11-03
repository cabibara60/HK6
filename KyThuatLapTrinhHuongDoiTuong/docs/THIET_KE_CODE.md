# SportHub — Thiết kế code

Ngày cập nhật: 2026-11-03. Phạm vi: bài cá nhân, môi trường phát triển local.

**Trạng thái: thiết kế ban đầu đã được triển khai thành MVP.** Source và hướng dẫn hiện hành ở [Context](context.md); bằng chứng ở [Context](context.md). Các chữ ký/cây thư mục bên dưới là bản thiết kế minh họa, không thay thế source thật.

**Quyết định triển khai mới nhất (2026-11-03):** giữ Spring Data JPA; dùng **Gradle** thay Maven; gộp frontend vào Spring Boot bằng **một Dockerfile ở gốc** và một compose.yaml cho app + PostgreSQL; cấu hình local trực tiếp trong application.yml/compose.yaml, không cần .env.example; gửi email để sau. CatalogService gộp nghiệp vụ danh mục để giữ ít lớp. Các phần bên dưới nói Maven/Nginx/.env hoặc “chưa có source” là mô tả lịch sử đã được thay thế bởi quyết định này. Pattern chỉ có comment ngắn ngay trong source; không cần ghi chú SOLID hoặc tài liệu pattern riêng.

Đọc [context.md](context.md) để tiếp tục công việc; nguồn yêu cầu và checklist nghiệm thu là bản đề xuất, không phải lịch sử hội thoại.

## 1. Lựa chọn kiến trúc

| Phương án | Lợi ích | Đánh đổi |
|---|---|---|
| **Một Spring Boot application, package theo chức năng — đề xuất chọn** | Một transaction cho sân, đơn và dụng cụ; dễ chạy Docker, phù hợp một người | Phải kiểm soát phụ thuộc giữa các package |
| Một application, gom tất cả controller/service/repository thành ba package | Khởi tạo nhanh | Một use case nằm rải ở nhiều nơi, khó tìm khi dự án lớn hơn |
| Nhiều service độc lập | Có thể triển khai riêng từng phần | Cần giải quyết transaction phân tán và vận hành nhiều service; vượt nhu cầu bài cá nhân |

Backend đề xuất Java 21 LTS, Spring Boot, Spring Security, Spring Data JPA, Jakarta Validation, Flyway, Maven Wrapper; PostgreSQL theo yêu cầu. Frontend đề xuất React + TypeScript + Vite; chưa chọn thư viện UI. Chốt và khóa phiên bản tương thích khi tạo skeleton, không mặc định lấy `latest`.

Không thêm Redis, message broker, event bus, generic CRUD framework hoặc lớp service interface chỉ có một implementation. Chỉ tạo interface ở ranh giới có nhu cầu thay thế thực sự; repository dùng interface của Spring Data. Thanh toán hiện tại là một bản ghi thu tiền CASH, không tạo abstraction cổng thanh toán trước.

```mermaid
flowchart LR
    UI[React: trang và API client] --> WEB[Controller + DTO + Security]
    WEB --> APP[Service: use case và transaction]
    APP --> DOMAIN[Entity: trạng thái và bất biến]
    APP --> REPO[Repository: truy vấn và khóa]
    REPO --> DB[(PostgreSQL)]
```

## 2. Cấu trúc thư mục dự kiến

```text
KyThuatLapTrinhHuongDoiTuong/
├── DE_XUAT_DU_AN.md                 # Có thật: yêu cầu
├── THIET_KE_CODE.md                 # Có thật: thiết kế này
├── context.md                      # Có thật: bàn giao
├── backend/                        # Dự kiến từ đây trở xuống
│   ├── pom.xml, mvnw, mvnw.cmd, Dockerfile
│   └── src/main/
│       ├── java/vn/edu/sporthub/
│       │   ├── SportHubApplication.java
│       │   ├── config/              # SecurityConfig, BookingProperties, ClockConfig
│       │   ├── common/              # ApiException, ErrorCode, ApiExceptionHandler, PageResponse
│       │   ├── auth/                # AuthController, AuthService, Login/Register DTO
│       │   ├── user/                # User, Role, UserRepository, CurrentUser
│       │   ├── court/               # Court, CourtClosure, controller/service/repository, DTO
│       │   ├── equipment/           # EquipmentType, controller/service/repository, DTO
│       │   ├── booking/             # Booking, RentalAllocation, BookingStatus, nghiệp vụ đặt sân
│       │   ├── payment/             # PaymentRecord, PaymentService, PaymentMethod, repository
│       │   └── dashboard/           # DashboardController, DashboardQueryService, projection
│       └── resources/
│           ├── application.yml
│           ├── application-demo.yml
│           └── db/migration/        # V1__create_schema.sql, migration tăng dần
├── frontend/
│   ├── package.json, lockfile, Dockerfile, nginx.conf
│   └── src/
│       ├── app/                    # Router, phiên đăng nhập, layout
│       ├── api/                    # fetch wrapper, csrf, kiểu lỗi và phân trang
│       ├── components/             # Thành phần dùng lại thực sự
│       └── features/
│           ├── auth/
│           ├── courts/             # Danh mục và lịch trống
│           ├── bookings/           # Đặt sân, đơn của tôi, chi tiết đơn
│           └── admin/              # Lịch, dụng cụ, thu tiền, cấu hình, dashboard
├── compose.yaml
├── .env.example
└── README.md                        # Cách chạy và demo sau khi có source
```

Trong mỗi feature backend, để entity, service, repository, controller ở cùng package lúc đầu; DTO đặt trong `dto/`. Tách thêm subpackage khi có nhiều lớp thực tế. `common` chỉ chứa cấu trúc dùng chung, không chứa BookingService hoặc quy tắc nghiệp vụ. `config` không gọi repository để xử lý đặt sân.

## 3. Mô hình đối tượng và trách nhiệm

| Lớp | Dữ liệu chính | Trách nhiệm / giới hạn |
|---|---|---|
| `User` | id, fullName, normalizedEmail, passwordHash, role, active | Tài khoản CUSTOMER/ADMIN; không cho request đăng ký chọn role |
| `Court` | id, name, hourlyPrice, active | Thông tin sân hiện tại; thay giá không sửa đơn cũ |
| `CourtClosure` | courtId, startsAt, endsAt, reason, createdBy | Khoảng đóng sân; cấm giao nhau với booking còn hiệu lực |
| `EquipmentType` | id, name, totalQuantity, rentalPrice, active | Tồn sử dụng được; không lưu cột available dễ lệch |
| `Booking` | customerId, courtId, thời gian, snapshot, status, requestKey/fingerprint | Aggregate root của đơn; bảo vệ chuyển trạng thái và tổng tiền |
| `RentalAllocation` | bookingId, equipmentTypeId, quantity, handedOverQuantity, returnedQuantity, snapshot | Thuộc Booking, không có API chỉnh trực tiếp số đã giao/trả |
| `PaymentRecord` | bookingId UNIQUE, amount, method, collectedAt, collectedBy | Một lần xác nhận thu CASH; không chứa paymentStatus thứ hai |

`Booking` chứa các dòng `RentalAllocation`; không cho controller gọi setter trạng thái. Dùng constructor/factory có kiểm tra và các phương thức có ý nghĩa nghiệp vụ. Entity dùng constructor JPA phù hợp, hạn chế setter công khai; không dùng Lombok `@Data` trên entity có quan hệ hai chiều.

```mermaid
classDiagram
    User "1" --> "0..*" Booking : customer
    Court "1" --> "0..*" Booking
    Court "1" --> "0..*" CourtClosure
    Booking "1" *-- "0..*" RentalAllocation
    EquipmentType "1" --> "0..*" RentalAllocation
    Booking "1" --> "0..1" PaymentRecord
    Booking : confirm(snapshot)
    Booking : cancel(reason, now)
    Booking : checkIn(now)
    Booking : returnAllEquipment()
    Booking : complete(now)
```

OOP thể hiện bằng đóng gói trạng thái, composition giữa Booking và dòng thuê, repository abstraction và trách nhiệm lớp rõ ràng. CUSTOMER và ADMIN là role của User, không tạo `Customer extends User`/`Admin extends User` khi dữ liệu và hành vi không đòi hỏi kế thừa. Không dùng inheritance chỉ để thêm design pattern vào báo cáo.

| Thành phần | Công việc |
|---|---|
| Controller | Parse/validate request, lấy principal, gọi một use case, trả DTO/status |
| Service | Phân quyền đối tượng, mở transaction, khóa, đọc lại dữ liệu, phối hợp entity/repository |
| Entity | Bất biến cục bộ: chuyển trạng thái, số lượng, snapshot bất biến |
| `BookingPolicy` | Hàm thuần kiểm tra slot, cửa sổ đặt/hủy/check-in; nhận thời điểm từ Clock |
| Repository | SQL/JPQL có tham số, projection, phân trang, khóa; không trả dữ liệu thừa |
| DTO | Hợp đồng HTTP; không chứa passwordHash, session ID hay fingerprint |

Entity không tự truy cập DB, không tự kiểm tra chồng lịch. Service kiểm tra các điều kiện cần dữ liệu khác như có tiền thu, sân đang sử dụng và tồn vật lý trước khi gọi hành vi entity. Không xem kiểm tra bên entity là đủ để chống tranh chấp giữa hai request.

## 4. Hợp đồng Java dự kiến

Các chữ ký sau là **phác thảo**, lược bỏ import, constructor và annotation; không phải source đã biên dịch.

```java
record CreateBookingRequest(Long courtId, OffsetDateTime startsAt,
        List<RentalItemRequest> rentalItems, UUID requestKey) {}
record RentalItemRequest(Long equipmentTypeId, Integer quantity) {}
record CancelBookingRequest(String reason) {}
record PageResponse<T>(List<T> content, int page, int size,
        long totalElements, int totalPages) {}

class BookingService {
    BookingDetailResponse create(long customerId, CreateBookingRequest request);
    BookingDetailResponse cancel(CurrentUser actor, long bookingId, String reason);
    BookingDetailResponse checkIn(long adminId, long bookingId);
    BookingDetailResponse returnEquipment(long adminId, long bookingId);
    BookingDetailResponse complete(long adminId, long bookingId);
}
class BookingQueryService {
    BookingDetailResponse detail(CurrentUser actor, long bookingId);
    PageResponse<BookingSummaryResponse> mine(long customerId, int page, int size);
    PageResponse<BookingSummaryResponse> adminList(LocalDate date,
            BookingStatus status, int page, int size);
}
class AvailabilityService {
    List<SlotAvailabilityResponse> forCourt(long courtId, LocalDate date);
}
class PaymentService {
    PaymentResponse recordCash(long adminId, long bookingId);
}
```

`CourtService` quản lý sân/đóng sân; `EquipmentService` quản lý danh mục/tồn; `AuthService` đăng ký tài khoản. Login/logout đi qua cơ chế Spring Security đã cấu hình, không tự chế mật khẩu/session. Chỉ tách BookingQueryService khi có các truy vấn danh sách/projection; không tạo service cho từng entity theo thói quen.

Request thuê phải có quantity > 0, ID không trùng; danh sách rỗng là không thuê. Không nhận customerId, endsAt, status, totalAmount, đơn giá, handedOverQuantity hoặc returnedQuantity từ request tạo đơn. Đề xuất Jackson từ chối trường lạ trên request ghi để lỗi gọi API dễ phát hiện.

Thời gian HTTP dùng OffsetDateTime; chuẩn hóa về Instant, PostgreSQL TIMESTAMPTZ. Chính sách giờ/ngày tính trong ZoneId `Asia/Ho_Chi_Minh`. Inject `Clock` vào service, không gọi `now()` rải rác. Số tiền Java BigDecimal, SQL NUMERIC(14,0), serialize chuỗi nguyên đồng; kiểm tra scale, dấu và giới hạn trước khi ghi.

Đề xuất serialize ID kiểu Long thành chuỗi trên JSON để frontend không mất độ chính xác khi vượt giới hạn số nguyên an toàn của JavaScript. Frontend dùng `type Id = string`; backend vẫn dùng Long. `bookingCode` chỉ để hiển thị; endpoint nội bộ dùng ID.

## 5. Dữ liệu và repository

Giữ bảy bảng và các chỉ mục/ràng buộc ở mục 14 của đề xuất. Không tạo bảng slot, tồn theo ngày hoặc payment_status trùng lặp. Mapping JPA dùng quan hệ LAZY; tắt Open Session in View. DTO được tạo từ projection hoặc từ dữ liệu đã fetch trong transaction đọc.

Các truy vấn cần có trước khi viết controller:

| Repository / truy vấn | Mục đích |
|---|---|
| CourtRepository.lockById(id) | Khóa sân bằng SELECT FOR UPDATE |
| EquipmentTypeRepository.lockById(id) | Khóa từng ID đã sắp tăng dần; kiểm tra đủ ID yêu cầu |
| BookingRepository.lockById(id) | Khóa booking cuối cùng nếu thao tác tác động lịch/dụng cụ |
| BookingRepository.findByCustomerIdAndRequestKey(...) | Replay chống tạo đơn lặp |
| BookingRepository.existsOverlap(courtId, start, end) | status khác CANCELLED, start cũ < end mới và end cũ > start mới |
| CourtClosureRepository.existsOverlap(...) | Cùng điều kiện khoảng nửa mở |
| RentalAllocationRepository.sumReservedByType(start, end) | GROUP BY equipmentTypeId; chỉ đơn chưa CANCELLED |
| RentalAllocationRepository.sumOutstandingByType(ids) | SUM(handed_over_quantity - returned_quantity), không lọc theo giờ kết thúc |
| PaymentRecordRepository.findByBookingId(id) | paymentStatus và replay xác nhận thu tiền |

Đặt tên constraint ổn định để phân biệt vi phạm UNIQUE(customer_id, request_key), UNIQUE(booking_code), UNIQUE(booking_id) của thu tiền. Kiểm tra CHECK, NOT NULL, FK và unique đầy đủ trong migration; annotation JPA không thay thế migration. Tên bảng/cột snake_case, enum lưu chuỗi. Không hard-delete sân/dụng cụ đang được tham chiếu.

Danh sách booking dùng projection và EXISTS payment_record hoặc join quan hệ một-một. Nếu cần dòng thuê cho nhiều đơn, lấy trang ID trước rồi truy vấn toàn bộ dòng thuê bằng IN và ghép theo bookingId; tránh fetch join collection cùng pagination. Availability lấy các booking/closure giao ngày và phân bổ dụng cụ bằng truy vấn theo tập, không thực hiện 16 vòng gọi DB cho 16 slot.

Chống chồng lịch dựa vào cùng một khóa bản ghi sân cho **tất cả** đường ghi, kể cả đóng/mở lịch. Không xem chỉ mục B-tree là ràng buộc chống overlap. Exclusion constraint PostgreSQL có thể bổ sung sau; không thay protocol khóa chung với court_closures.

## 6. Transaction, khóa và idempotency

### 6.1. Quy ước chung

- Dùng transaction DB ở READ COMMITTED và khóa ghi bi quan, không dùng `synchronized` làm bảo đảm dữ liệu.
- Thứ tự: **sân → các loại dụng cụ tăng dần ID → booking**. Không khóa booking rồi quay lại khóa sân/dụng cụ. Truy vấn khóa dụng cụ từng ID theo thứ tự rõ ràng, không dựa vào thứ tự bất định của một tập IN.
- Thu tiền chỉ khóa booking, không lấy thêm khóa sân/dụng cụ. Chỉnh danh mục dụng cụ khóa các loại dụng cụ liên quan; không lấy khóa sân sau đó. Trường hợp này không tạo vòng chờ ngược thứ tự.
- Với đơn đã có, có thể đọc projection gồm courtId/equipmentTypeId để lập danh sách khóa, sau đó phải đọc lại trạng thái authoritative sau khi có khóa. Không dùng entity đã được load vào persistence context trước lúc chờ khóa mà không refresh. Sân và các dòng thuê của booking là bất biến sau tạo.
- Khi kết thúc chờ khóa, lấy lại `now` từ Clock để kiểm tra hạn đặt, hủy và check-in. Tránh dùng thời điểm cũ khiến request quá hạn vẫn thành công.
- Mọi đường sửa active, giá, totalQuantity, closure và booking đều dùng khóa trên cùng bản ghi liên quan. Không có SQL ghi ngoài quy ước này ở controller hoặc tác vụ nền.
- Chỉ làm DB và tính toán trong transaction. Không gọi mạng, gửi email hoặc render dữ liệu dài khi đang giữ khóa.

### 6.2. Tạo booking

1. Lấy customerId từ phiên; validate hình dạng request và chuẩn hóa startsAt về Instant. Sắp rentalItems theo equipmentTypeId; từ chối ID trùng.
2. Tính fingerprint SHA-256 từ courtId, Instant bắt đầu và các cặp ID/quantity đã chuẩn hóa. Không hash trực tiếp raw JSON, không đưa giá hiện tại hoặc requestKey vào fingerprint. Hai offset biểu diễn cùng một Instant tạo cùng nội dung chuẩn hóa.
3. Tìm `(customerId, requestKey)` trước kiểm tra active/thời hạn. Nếu đã có: fingerprint trùng thì trả đơn cũ, khác thì 409 REQUEST_KEY_REUSED. Replay vẫn trả đơn cũ nếu giờ đặt đã qua, giá đã đổi hoặc đơn đã hủy; không tạo đơn thay thế.
4. Mở transaction; khóa sân, khóa dụng cụ tăng dần; đọc lại key. Dùng thời điểm mới để kiểm tra slot, thời hạn, sân/dụng cụ active, closure và overlap.
5. Kiểm tra từng dụng cụ: `reservedInRequestedInterval + requested <= totalQuantity`. Tất cả truy vấn kiểm tra chạy sau khóa. Đây là khả dụng theo lịch; tồn vật lý sẽ được kiểm tra lại ở check-in.
6. Tính endsAt = startsAt + 60 phút; chụp tên/giá sân và dụng cụ. `courtSubtotal = courtPriceSnapshot`; `rentalSubtotal = Σ(unitPriceSnapshot × quantity)`; `totalAmount = courtSubtotal + rentalSubtotal`. Không làm tròn tùy ý VND hoặc tin tổng từ client.
7. Tạo Booking CONFIRMED và toàn bộ RentalAllocation trong cùng transaction. Ghi requestKey/fingerprint và bookingCode duy nhất. Commit rồi trả 201.
8. Nếu UNIQUE(customer_id, request_key) tranh chấp: để transaction hiện tại rollback hoàn toàn, đọc lại trong transaction mới rồi áp dụng bước replay. Không bắt lỗi constraint và tiếp tục query trong transaction PostgreSQL đã thất bại. Replay trả 200 với cùng ID.

Đề xuất `TransactionTemplate` cho `BookingService.create()` để phạm vi catch nằm ngoài transaction, không bị self-invocation bỏ qua proxy của `@Transactional`. Các public command còn lại có thể dùng `@Transactional` nếu không cần phục hồi sau lỗi unique. Không gọi phương thức transactional nội bộ cùng instance để mở transaction mới.

```text
create(actor, request):                           // giả mã, không phải Java chạy được
    normalized = validateAndNormalize(request)
    fingerprint = fingerprintOf(normalized)
    previous = readByCustomerAndRequestKey(actor.id, request.key)
    if previous exists: return replayOrConflict(previous, fingerprint)
    try:
        return transactionTemplate.execute:
            lock court; lock equipment IDs ascending
            recheck key, permissions, policy, closures and allocations
            create booking with snapshots; flush
            return DTO with created = true
    catch unique violation for customer/request_key only:
        return replayOrConflict(readInNewTransaction(...), fingerprint)
```

Vi phạm unique bookingCode không được hiểu thành replay requestKey. Dùng mã ngẫu nhiên đủ dài và UNIQUE ở DB; khi thực sự va chạm, tạo lại mã bằng transaction mới với số lần thử hữu hạn. Timeout khóa/deadlock không trả thành “đặt thành công”; rollback và trả lỗi retryable được chuẩn hóa.

### 6.3. Các command còn lại

| Use case | Khóa / kiểm tra sau khóa | Kết quả nguyên tử |
|---|---|---|
| Khách hủy | Sân → dụng cụ → booking; chủ đơn, CONFIRMED, chưa thu tiền, `start - now >= 120 phút` | CANCELLED + lý do/thời điểm; không cập nhật cột tồn |
| Admin hủy | Cùng thứ tự; CONFIRMED, chưa thu tiền, lý do bắt buộc | Cho phép xử lý khách không đến sau giờ bắt đầu |
| Check-in | Cùng thứ tự; CONFIRMED, trong `[start - 15 phút, end)`, không có đơn khác CHECKED_IN cùng sân | Đổi CHECKED_IN và set toàn bộ handedOverQuantity = quantity |
| Trả dụng cụ | Cùng thứ tự; CHECKED_IN | Set returnedQuantity = handedOverQuantity cho toàn bộ dòng; không trả từng phần; đơn không thuê thì no-op |
| Hoàn tất | Cùng thứ tự; CHECKED_IN, có payment_record, mọi dòng đã trả đủ | COMPLETED + completedAt; không bắt buộc đợi hết giờ |
| Thu CASH | Khóa booking; chỉ CHECKED_IN; server lấy amount = totalAmount đã lưu | Tạo duy nhất PaymentRecord; không nhận amount từ client; không đổi trạng thái sử dụng sân |
| Tạo đóng sân | Khóa sân; khoảng hợp lệ, không giao booking chưa CANCELLED | Tạo closure; không âm thầm hủy đơn đang có |
| Ngừng sân | Khóa sân; không có đơn CHECKED_IN hoặc CONFIRMED còn hiệu lực | active = false; giữ lịch sử |
| Giảm tồn/ngừng thuê | Khóa loại dụng cụ; không có phân bổ còn hiệu lực hoặc món đã giao chưa trả | Cập nhật danh mục; không giảm tồn bằng cách sửa booking |

Trước check-in, `physicalAvailable = totalQuantity - SUM(handedOverQuantity - returnedQuantity)` trên **mọi** dòng chưa trả, kể cả booking đã quá giờ. Nếu thiếu bất kỳ loại nào thì rollback cả check-in; không giao một phần. Đơn không thuê dụng cụ bỏ qua bước giao/trả, nhưng vẫn cần thu tiền để complete.

Phân bổ còn hiệu lực khi booking chưa CANCELLED và endsAt > now, bao gồm đơn đã bắt đầu chưa check-in. Khoảng `[start, end)` cho phép 18:00–19:00 nằm cạnh 19:00–20:00. Đơn COMPLETED sớm vẫn giữ phân bổ đến endsAt theo quy tắc chưa CANCELLED trong đề xuất. Sân đang có đơn CHECKED_IN chặn check-in tiếp theo dù đã quá giờ; không tự complete bằng scheduler.

Retry check-in khi đã CHECKED_IN trả trạng thái hiện tại, không cộng handedOverQuantity lần nữa; retry return khi vẫn CHECKED_IN và đã trả đủ là no-op thành công. Retry complete khi đã COMPLETED trả cùng đơn. Thu tiền lại trả bản ghi cũ nếu method CASH và amount khớp totalAmount đã lưu, kể cả đơn đã complete; bản ghi mâu thuẫn trả 409. Client không gửi amount/method, nên không thể dùng retry để đổi số tiền thu. Hủy lại hoặc gọi check-in/return sau trạng thái kế tiếp trả 409 nếu chưa có hợp đồng replay được thống nhất. Luôn kiểm tra quyền trước khi trả dữ liệu replay.

## 7. API, bảo mật và lỗi

Nguồn danh mục endpoint đầy đủ: mục 16 của [đề xuất](DE_XUAT_DU_AN.md). Prefix `/api`; controller chia theo feature, route admin có `/api/admin`. Không thêm endpoint PATCH status chung.

| Controller | Route và command chính |
|---|---|
| AuthController / Security | `/auth/csrf`, `/auth/register`, `/auth/login`, `/auth/me`, `/auth/logout` |
| CourtController | GET `/courts`, `/courts/{id}`, `/courts/{id}/availability` |
| EquipmentController | GET `/equipment-types` |
| BookingController | POST `/bookings`; GET `/bookings/mine`, `/bookings/{id}`; POST `/bookings/{id}/cancel` |
| AdminBookingController | GET `/admin/bookings`; POST `/{id}/check-in`, `/return-equipment`, `/complete` dưới prefix này |
| AdminPaymentController | POST `/admin/bookings/{id}/collect-cash`; không có body chứa amount |
| AdminCourtController | GET/POST `/admin/courts`; PATCH `/admin/courts/{id}` |
| AdminCourtClosureController | GET/POST `/admin/court-closures`; DELETE `/admin/court-closures/{id}` |
| AdminEquipmentController | GET/POST `/admin/equipment-types`; PATCH `/admin/equipment-types/{id}` |
| DashboardController | GET `/admin/summary?date=...` |

Ví dụ body tạo đơn; UUID/key giữ nguyên khi retry cùng nội dung:

```json
{
  "courtId": "1",
  "startsAt": "2026-11-10T18:00:00+07:00",
  "rentalItems": [{"equipmentTypeId": "1", "quantity": 2}],
  "requestKey": "e3683aee-758a-4589-bb98-7bf188709e79"
}
```

Ngày trong ví dụ chỉ để minh họa, không dùng làm seed cố định. `BookingDetailResponse` gồm id/code, snapshot tên sân và giá, startsAt/endsAt, status, paymentStatus suy ra, tổng tiền, rentalItems gồm số đặt/giao/trả, và availableActions. Quyền hiện trên UI chỉ hỗ trợ thao tác; server kiểm tra lại trong command. Tổng tiền trả chuỗi, ví dụ `"150000"`.

Lỗi thống nhất:

```json
{
  "code": "COURT_UNAVAILABLE",
  "message": "Sân không còn trống trong khung giờ đã chọn.",
  "fieldErrors": {},
  "requestId": "opaque-correlation-id"
}
```

- 400: dữ liệu/slot/amount không hợp lệ; 401: chưa đăng nhập; 403: sai role/CSRF; 404: không tồn tại hoặc không thuộc quyền xem; 409: xung đột trạng thái/tồn/lịch/requestKey. Đề xuất 503 cho timeout khóa/deadlock đã rollback để client hiểu có thể thử lại.
- Chuẩn hóa cả lỗi trong security filter chain qua AuthenticationEntryPoint/AccessDeniedHandler; ControllerAdvice một mình không bắt toàn bộ lỗi xác thực/CSRF.
- Session cookie HttpOnly, SameSite phù hợp; Secure khi HTTPS. Login đổi session ID. Không lưu JWT/session ID trong localStorage. Password hash bằng encoder chuẩn của Spring Security.
- CSRF cho mọi thao tác ghi, gồm login/register/logout. Frontend lấy token qua GET `/auth/csrf`, gửi header đúng tên do server cung cấp; lấy lại token sau login/logout. Không retry tự động command khi chưa biết kết quả.
- Cùng origin qua Nginx `/api`; phát triển qua Vite proxy. Nếu cần cross-origin, allowlist origin cụ thể và credentials, không wildcard.
- Service kiểm tra chủ đơn từ authenticated principal; biết ID/bookingCode không cấp quyền. Truy vấn availability không trả tên/email khách khác. Admin route cần ADMIN; đăng ký chỉ tạo CUSTOMER.
- SQL có tham số; không ghép chuỗi điều kiện từ input. Không log mật khẩu, cookie, CSRF token, request body xác thực hoặc trả stack trace cho client. Text lý do/tên hiển thị bằng cơ chế escape mặc định của React.

## 8. Frontend và dashboard

Trang khách: đăng ký/đăng nhập, danh sách sân, lịch trống theo ngày, form đặt và thuê, đơn của tôi, chi tiết đơn. Trang admin: lịch trong ngày, chi tiết vận hành, danh mục sân/closure, dụng cụ, dashboard. Chưa chốt visual design hoặc thư viện UI.

`api/client.ts` phụ trách credentials, CSRF, JSON, lỗi chung; các feature có hàm API riêng. Dùng state component và context phiên đăng nhập trước, chỉ bổ sung state library khi có nhu cầu. Khi 401, đưa người dùng về đăng nhập có đường dẫn quay lại; khi 409 lịch/tồn, tải lại availability và cho người dùng chọn lại.

Form đặt tạo requestKey một lần cho một lần gửi có nội dung cố định; giữ key và payload qua lỗi mạng/timeout hoặc reload bằng sessionStorage nếu cần. Không chỉ disable nút để chống trùng. Khi chưa rõ request cũ đã thành công hay chưa, retry nguyên payload/key trước; chỉnh payload cho lần đặt mới phải tạo key mới. Xóa dữ liệu retry khi hoàn tất hoặc logout. Không lưu token/mật khẩu trong bộ nhớ này.

Tổng tiền ở UI là ước tính; backend tính lại và trả snapshot authoritative. Danh mục trả totalQuantity không có nghĩa mọi slot đều còn số đó. Tải lại đơn sau command; không optimistic-update thu tiền/giao/trả trước khi server xác nhận.

DashboardQueryService dùng truy vấn tổng hợp riêng theo metric: số đơn theo trạng thái và startsAt; tổng đã thu theo payment_records.collected_at; tổng dụng cụ đã giao chưa trả tại thời điểm xem, không giới hạn theo ngày của đơn. Tham số date là ngày địa phương, mặc định hôm nay tại cơ sở, chuyển thành `[đầu ngày, đầu ngày tiếp theo)` ở UTC. Bản đầu không thêm báo cáo khoảng ngày.

Không cộng amount sau join nhiều rentalItems vì sẽ nhân doanh thu. Doanh thu dự kiến và tiền thực thu là hai chỉ số khác nhau, phải ghi nhãn đúng. Không có yêu cầu thống kê nâng cao, realtime websocket hoặc lịch sử kế toán trong MVP.

## 9. Cấu hình, chạy máy khác và seed

Đề xuất ba service Compose: PostgreSQL, backend, frontend Nginx. Chỉ frontend công bố APP_PORT; Nginx chuyển `/api` tới backend. Nếu cần debug backend/DB, dùng cấu hình dev riêng với cổng được giới hạn cho máy local. Chờ DB healthy trước startup backend; backend vẫn phải báo lỗi kết nối/migration rõ ràng.

Flyway tạo schema; Hibernate dùng `ddl-auto=validate`, không `create`/`update` thay migration. DB dùng named volume để restart không mất dữ liệu. `.env.example` chứa tên biến và placeholder; `.env` không commit. Không đưa mật khẩu thật vào file Docker, seed SQL hoặc tài liệu bàn giao.

Seed dữ liệu demo chỉ khi bật profile demo và có tài khoản/mật khẩu được cấp qua biến môi trường. Seed idempotent, có kiểm tra dữ liệu đã tạo; không reset dữ liệu mỗi lần restart. Theo đề xuất: 3 sân, 10 vợt, tài khoản ADMIN/CUSTOMER, các đơn đại diện cho trạng thái. Ngày demo tính từ Clock ở múi giờ cơ sở, không khóa cứng ngày trong ví dụ API. Số tiền seed phải khớp snapshot và payment_records.

Các lệnh dự kiến sau khi source được triển khai; **chưa chạy được ở trạng thái tài liệu hiện tại**:

```powershell
# Tại thư mục backend; chỉ biên dịch/package, không tạo thêm test tự động
.\mvnw.cmd -DskipTests package

# Tại thư mục frontend; sau khi có package.json và lockfile
npm ci
npm run build

# Tại thư mục dự án; sau khi có compose.yaml và .env hợp lệ
docker compose config
docker compose up --build
```

Không xóa volume dữ liệu để “kiểm tra nhanh”. Nghiệm thu volume mới dùng project Compose/volume riêng có tên rõ ràng. Khi người dùng yêu cầu viết test, ưu tiên PostgreSQL thật hoặc Testcontainers cho concurrency; H2/mock không chứng minh được protocol khóa PostgreSQL.

## 10. Thứ tự triển khai và điểm kiểm chứng

Đây là thứ tự phụ thuộc, chưa phải lịch theo tuần. Chưa biết hạn nộp và rubric, chưa cam kết thời lượng.

| Bước | Phần code cần tạo | Điều kiện để chuyển bước |
|---|---|---|
| 0 | Chốt mặc định mục 13 đề xuất, framework/rubric và phiên bản toolchain | Người dùng xác nhận phạm vi; đánh dấu quyết định trong context |
| 1 | Backend/frontend skeleton, cấu hình DB, Flyway, .env.example, Compose | Backend compile, frontend build; migration chạy trên DB mới |
| 2 | User/auth, session/CSRF, role, lỗi chung | Đăng ký chỉ CUSTOMER; sai role/CSRF bị chặn; không lộ passwordHash |
| 3 | Court/equipment/closure, đọc availability và quyền admin | Slot đúng giờ, closure hợp lệ, không lộ thông tin khách |
| 4 | Booking/RentalAllocation, snapshot, tạo đơn và idempotency | Hai request tranh sân/dụng cụ không vượt khả dụng; retry không tạo thêm đơn |
| 5 | Hủy/check-in/trả/CASH/complete | Chuyển trạng thái đúng, rollback nguyên tử, không giao/thu hai lần |
| 6 | Các trang khách/admin và summary | UI phản ánh lỗi thật; tổng thu khớp payment_records; truy vấn không N+1 |
| 7 | Seed, README, kịch bản demo và ghi bằng chứng | Clone sạch chạy được; restart giữ dữ liệu; đổi APP_PORT hoạt động |

Không tự thêm automated test vì hướng dẫn người dùng chỉ cho viết test khi được yêu cầu. Vẫn cần thực hiện build/compile và kiểm chứng thủ công/API/database thực tế khi có ứng dụng. Nếu không có Docker/PostgreSQL hoặc thiếu môi trường, ghi phần chưa xác minh; không đánh dấu các ca concurrency đã đạt.

### Ma trận nối thiết kế với nghiệm thu

| Nhóm trong mục 19 đề xuất | Thành phần chịu trách nhiệm | Bằng chứng cần có khi triển khai |
|---|---|---|
| AUTH | SecurityConfig, AuthService, BookingQueryService | CUSTOMER không nâng role; 401/403/404 đúng, CSRF thật |
| BOOK | BookingPolicy, BookingService, repository khóa | Slot biên, hai request cùng sân, key trùng/cùng payload/khác payload |
| RENT | RentalAllocation, truy vấn reserved/outstanding | Hai sân tranh vợt; quá giờ chưa trả; rollback không giao dở |
| STATE | Entity Booking + service command | Hủy đúng mốc 120 phút, cửa sổ check-in, replay các hành động |
| PAY | PaymentService, UNIQUE payment_records.booking_id | Chỉ thu CHECKED_IN, amount từ snapshot, không ghi thu hai lần |
| DATA | Snapshot và guard sửa danh mục | Đổi giá không đổi đơn; 10:05 đơn 10:00–11:00 vẫn chặn giảm tồn |
| UI / REPORT | API client, trang admin, DashboardQueryService | Không báo thành công khi 409; thu theo collected_at và múi giờ |
| RUN | Compose, Flyway, demo seed, README | DB mới chạy được, restart giữ dữ liệu, seed không trùng |

## 11. Điểm cần duyệt và rủi ro còn lại

1. **Phạm vi triển khai:** yêu cầu hiện tại là thiết kế code và tạo context; chưa có xác nhận viết toàn bộ ứng dụng. Các hiện vật được tạo trong bước này là tài liệu.
2. **Rubric:** cần xác nhận giảng viên cho Spring Boot/JPA/React và yêu cầu kế thừa cụ thể. Nếu bắt buộc Java thuần hoặc desktop, điều chỉnh tầng giao diện/persistence trước khi tạo skeleton; giữ nguyên mô hình nghiệp vụ khi phù hợp.
3. **Mặc định:** cơ sở cầu lông, slot 60 phút, giờ 06–22, thời hạn 30 ngày và hủy 120 phút vẫn là mặc định đề xuất. PostgreSQL/Java, bài cá nhân và hoãn cổng thanh toán là quyết định đã có.
4. **Chính sách khóa:** thiết kế mới là protocol cần triển khai và nghiệm thu đồng thời; một đường ghi bỏ khóa có thể phá tính đúng dù các API khác đúng.
5. **Các lựa chọn chi tiết mới:** Java 21, Maven, ID JSON dạng chuỗi, fingerprint SHA-256, lỗi retryable 503 và quy tắc retry trạng thái kế tiếp là đề xuất kỹ thuật, chưa phải quyết định đã được người dùng duyệt.
6. **Chưa triển khai:** chưa có source, schema migration chạy thật, UI, seed, Docker hay tài khoản demo. Không sử dụng tài liệu này như bằng chứng ứng dụng đã hoạt động.

## 12. Tài liệu kỹ thuật tham chiếu

- [PostgreSQL — Explicit Locking](https://www.postgresql.org/docs/current/explicit-locking.html): cơ chế khóa dòng, thời gian giữ khóa và nguy cơ deadlock. Protocol sân → dụng cụ → booking ở trên là thiết kế riêng của SportHub, cần kiểm chứng khi triển khai.
- [Spring Security — CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html): xử lý token với ứng dụng JavaScript, lấy token mới sau xác thực/logout. Chốt cấu hình cụ thể theo phiên bản framework đã chọn.

Hai nguồn trên được tra cứu ngày 2026-11-03. Không coi trang `current` là phiên bản dependency đã khóa. Bằng chứng kiểm tra tài liệu trong lần bàn giao này được ghi ở context.md.
