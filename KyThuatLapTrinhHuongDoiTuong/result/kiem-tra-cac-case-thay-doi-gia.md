# Kiểm tra các case admin thay đổi giá khi khách đặt và thanh toán

Ngày kiểm tra: **12/11/2026**, múi giờ Asia/Saigon. Phạm vi: mã nguồn local SportHub và bộ unit test backend hiện có.

**Chỉ kiểm tra và lập báo cáo; không sửa logic, không thêm test, không thay đổi giá hoặc tạo đơn trên hệ thống đang chạy.**

## 1. Trả lời trực tiếp

- **Khách đã tạo đơn, đang nhìn số tiền trên chi tiết đơn hoặc trang thanh toán:** admin sửa giá danh mục không tính lại số tiền của đơn đó. Khách thanh toán theo giá đã lưu trong đơn, nếu trạng thái đơn vẫn cho phép thanh toán.
- **Khách mới mở form và chưa tạo đơn:** số tiền trên form chưa được giữ giá. Khi gửi yêu cầu đặt, backend lấy giá từ database trong transaction tạo đơn. Nếu admin đã lưu giá mới trước khi backend lấy khóa và đọc mặt hàng/sân, đơn dùng **giá mới**, dù khách vừa nhìn thấy giá cũ trên form.
- **Admin đổi giá đúng lúc backend đang tạo đơn:** bên lấy khóa bản ghi trước quyết định thứ tự. Nếu transaction tạo đơn đọc giá cũ trước thì đơn giữ giá cũ; admin cập nhật sau không sửa giá của đơn. Nếu admin cập nhật và commit trước thì đơn lấy giá mới. Đây là kết luận từ code và cơ chế khóa, **chưa tái hiện bằng hai transaction thật trong lượt kiểm tra này**.
- **Khách vẫn có thể đặt thành công khi chỉ thay đổi giá**, nếu còn sân/dụng cụ, thời gian và dữ liệu hợp lệ, đồng thời không gặp lỗi transaction. Code hiện tại **không từ chối chỉ vì giá trên form khác giá backend** và **chưa có bước yêu cầu khách đồng ý lại với giá mới**.

Ví dụ: khách thấy sân **150.000đ**, admin đổi thành **200.000đ**. Nếu đơn chưa tồn tại và backend đọc mức 200.000đ khi xử lý đặt, đơn tạo ra là **200.000đ**. Nếu đơn đã được tạo với 150.000đ trước đó, đơn vẫn là **150.000đ** khi thanh toán.

## 2. Mức độ kiểm chứng

| Nhãn | Ý nghĩa |
|---|---|
| CODE | Đã đọc đường đi liên quan trong mã nguồn; chưa chạy trực tiếp tình huống này. |
| TEST LIÊN QUAN | Có test hiện hữu đã chạy thành công cho một phần hành vi; không đồng nghĩa đã thử toàn bộ case đổi giá. |
| CẦN INTEGRATION/E2E | Cần chạy database, transaction hoặc trình duyệt thật để xác nhận hành vi đồng thời và trải nghiệm thực tế. |

**Không gắn nhãn PASS cho các case đổi giá chỉ suy ra từ code.** Bộ test hiện có không trực tiếp mô phỏng admin đổi giá giữa lúc khách xem form, tạo đơn và thanh toán.

## 3. Các case đặt sân

Điều kiện chung: sân hoạt động, khung giờ còn trống, khách đăng nhập và yêu cầu hợp lệ. Giá dưới đây là ví dụ để dễ đối chiếu.

| ID | Thời điểm / thao tác | Khách đặt được không? | Giá của đơn theo code hiện tại | Kiểm chứng |
|---|---|---|---|---|
| S01 | Khách thấy 150.000đ; admin lưu 200.000đ xong; khách mới gửi đặt. | Có, nếu điều kiện chung thỏa mãn. | 200.000đ; không yêu cầu xác nhận lại mức tăng trước khi tạo. | CODE; cần E2E. |
| S02 | Khách thấy 200.000đ; admin lưu giảm còn 150.000đ; khách mới gửi đặt. | Có. | 150.000đ; backend không giữ mức cũ cao hơn trên form. | CODE. |
| S03 | Transaction tạo đơn đã khóa và đọc sân giá 150.000đ; admin bắt đầu sửa lên 200.000đ. | Có nếu transaction hoàn tất. Admin có thể phải chờ khóa. | Đơn đó 150.000đ; cập nhật admin thành công sau đó áp dụng cho lượt đặt tiếp theo. | CODE; CẦN INTEGRATION/E2E. |
| S04 | Admin khóa sân, sửa thành 200.000đ; yêu cầu đặt tới khi admin chưa commit. | Có nếu chờ khóa thành công và dữ liệu vẫn hợp lệ. | Sau khi admin commit, transaction đặt đọc 200.000đ. | CODE; CẦN INTEGRATION/E2E. |
| S05 | Admin lấy khóa nhưng transaction cập nhật bị rollback; khách đang chờ đặt. | Có nếu lấy được khóa trong giới hạn chờ. | Giá đã commit trước đó, ví dụ 150.000đ; không lấy giá bị rollback. | Suy luận từ transaction; CẦN INTEGRATION/E2E. |
| S06 | Khách đã tạo đơn 150.000đ; admin đổi lên 200.000đ trước khi khách mở thanh toán. | Đơn đã tồn tại; được thanh toán nếu trạng thái hợp lệ. | 150.000đ theo snapshot trong đơn. | CODE; TEST LIÊN QUAN về số tiền checkout. |
| S07 | Khách đã mở checkout cho đơn 150.000đ; admin đổi giá danh mục thành 200.000đ trong lúc khách trả tiền. | Thanh toán được nếu giao dịch và trạng thái hợp lệ. | 150.000đ; không đối chiếu lại giá danh mục mới. | CODE; TEST LIÊN QUAN về callback; cần E2E đổi giá thật. |
| S08 | Khách tạo đơn mới bằng requestKey mới sau lần đổi giá; đơn cũ vẫn còn. | Có nếu chọn lịch còn chỗ. | Đơn mới dùng giá đọc tại lần tạo mới; đơn cũ giữ giá cũ. Đặt lại đúng lịch đã bị chiếm có thể thất bại do trùng lịch. | CODE. |

## 4. Các case thuê thiết bị

Thuê dụng cụ đi qua `ReservationPage` với chế độ rental và `BookingService.createRental`. Đây là đơn thuê độc lập; luồng đặt sân hiện tại từ chối việc đính kèm danh sách thuê dụng cụ vào yêu cầu đặt sân.

| ID | Thời điểm / thao tác | Khách đặt được không? | Giá của đơn theo code hiện tại | Kiểm chứng |
|---|---|---|---|---|
| T01 | Form hiện vợt 30.000đ/cái, số lượng 2; admin lưu 40.000đ/cái trước khi khách gửi thuê. | Có nếu còn đủ 2 cái và yêu cầu hợp lệ. | 2 × 40.000đ = 80.000đ, dù tổng cũ trên form là 60.000đ. | CODE; cần E2E. |
| T02 | Giá thuê giảm từ 40.000đ còn 30.000đ trước khi backend đọc thiết bị. | Có nếu còn hàng. | 2 × 30.000đ = 60.000đ. | CODE. |
| T03 | Transaction thuê khóa và đọc thiết bị giá 30.000đ trước; admin sửa giá sau. | Có nếu các điều kiện còn lại hợp lệ. Admin phải chờ nếu cùng bản ghi. | Đơn hiện tại giữ 30.000đ/cái; không bị đổi thành 40.000đ/cái khi thanh toán. | CODE; CẦN INTEGRATION/E2E. |
| T04 | Admin khóa và commit giá mới trước transaction thuê đọc thiết bị. | Có nếu còn hàng và không hết thời gian chờ. | Giá mới cho thiết bị đó. | CODE; CẦN INTEGRATION/E2E. |
| T05 | Đơn thuê đã tạo: 2 cái × 30.000đ; admin đổi giá trước thanh toán. | Thanh toán được nếu trạng thái hợp lệ. | Vẫn 60.000đ; đơn lưu đơn giá và thành tiền từng dòng. | CODE; cần E2E cho đơn thuê. |
| T06 | Giỏ thuê có nhiều loại; admin đổi giá một hoặc nhiều loại khi transaction thuê đang lần lượt lấy khóa. | Có nếu tất cả loại còn đủ và transaction thành công. | Mỗi dòng dùng giá backend đọc sau khi lấy khóa của chính loại đó. Có thể khác các giá khách đã thấy trên form. | CODE; CẦN INTEGRATION/E2E với nhiều bản ghi. |
| T07 | Admin vừa đổi giá vừa giảm tồn kho hoặc ngừng hoạt động. | Không thể kết luận chỉ từ giá. Cập nhật admin có thể bị từ chối khi thiết bị đang được dùng; hoặc đơn thuê có thể thất bại nếu thiết bị không hoạt động/không đủ số lượng khi kiểm tra. | Không tạo đơn thành công thì không có mức tiền mới để thanh toán. Đơn đã tạo giữ snapshot giá. | CODE; cần kiểm tra riêng theo tình trạng phân bổ. |

Lưu ý T06: khóa theo từng thiết bị không có nghĩa toàn bộ danh mục được chụp tại một thời điểm duy nhất. Ví dụ loại A được đọc trước lần admin đổi A, còn loại B được đọc sau lần admin đổi B, thì đơn có thể lưu giá cũ của A và giá mới của B. Các dòng vẫn tự nhất quán giữa đơn giá, số lượng và tổng tiền; cần integration test để tái hiện đúng thứ tự transaction.

## 5. Thanh toán, gửi lại yêu cầu và lỗi đồng thời

| ID | Case | Kết quả theo code hiện tại | Kiểm chứng |
|---|---|---|---|
| P01 | Đơn đã lưu 150.000đ; mở SePay sau khi admin đổi giá danh mục. | Checkout lấy tổng tiền của đơn: 150.000đ. | CODE; test `confirmedBookingCanOpenSandboxCheckout` kiểm tra `order_amount`, chưa có thao tác đổi giá. |
| P02 | Đơn thực tế đã tạo 200.000đ do đổi giá; callback SePay báo số tiền cũ hoặc số tiền khác số tiền phải trả. | Code có kiểm tra số tiền; callback sai tiền không được xác nhận thanh toán thành công. Test hiện hữu chỉ thử `transaction_amount = 1`, không mô phỏng chuyển thiếu tiền thật hoặc chứng minh cách hoàn tiền của nhà cung cấp. | TEST LIÊN QUAN: `mismatchedAmountCannotConfirmPayment`. |
| P03 | Đơn có snapshot giá cũ; khách thanh toán VNPAY sau đổi giá. | Yêu cầu thanh toán lấy tổng tiền đơn; callback kiểm tra số tiền của lần thanh toán và tổng tiền đơn. Không đọc lại giá danh mục. | CODE; chưa chạy giao dịch VNPAY thật hoặc test riêng trong lượt này. |
| P04 | Thu tiền mặt cho đơn đã tạo trước đổi giá. | `Payment` lấy `booking.getTotalAmount()`, giữ giá đơn. Vẫn phải thỏa điều kiện trạng thái/đơn đang chờ thanh toán khác. | CODE; test hiện hữu có kiểm tra chặn thu tiền khi đang chờ checkout. |
| P05 | Khách bấm đặt, server đã tạo đơn nhưng client mất phản hồi; sau đó admin đổi giá và client gửi lại cùng requestKey, cùng nội dung. | Trả lại đơn đã tồn tại, giữ giá đã chốt của đơn đó. Không tạo đơn mới hoặc tự tính lại giá khi replay. | CODE; chưa có test trực tiếp cho replay kèm đổi giá. |
| P06 | Client gửi lại cùng requestKey nhưng sửa sân, giờ hoặc danh sách thuê. | Fingerprint khác sẽ bị từ chối; đây là xung đột nội dung yêu cầu, không phải cơ chế phát hiện giá đã đổi. | CODE. |
| P07 | Admin và khách tranh khóa lâu, vượt giới hạn chờ. | Không đảm bảo đặt thành công; một thao tác có thể lỗi/rollback. Cấu hình database đặt `lock_timeout = 5s`, transaction tạo đơn có timeout 15s. Không coi đây là lỗi “giá đã thay đổi”. | CODE; chưa đo thời gian thực tế hay xác minh thông báo UI. |
| P08 | Trong lúc tranh khóa, khách khác đặt mất sân hoặc thuê hết thiết bị. | Yêu cầu có thể bị từ chối vì lịch/tồn kho dù giá hợp lệ. Thay đổi giá không bảo đảm còn chỗ và không thay thế các kiểm tra này. | CODE; CẦN INTEGRATION/E2E. |

## 6. Vì sao có kết quả trên

1. **Giá form là giá hiển thị:** `BookingSummaryPanel` dùng `court.hourlyPrice` hoặc `selected.equipment[].rentalPrice` đã tải về. Tổng tiền hiển thị trên form không phải một cam kết giữ giá từ server.
2. **Request tạo đơn không gửi giá đã thấy:** `BookingRequest`/`RentalRequest` gửi định danh, thời gian, số lượng và `requestKey`; không có trường giá dự kiến hoặc phiên bản giá để backend phát hiện sự khác biệt.
3. **Tạo đơn và cập nhật giá cùng khóa bản ghi:** `CourtRepository.lockById` và `EquipmentRepository.lockById` dùng `PESSIMISTIC_WRITE`; `BookingService` và `CatalogService` cùng dùng các khóa này. Transaction tạo đơn dùng `READ_COMMITTED`.
4. **Đơn lưu snapshot:** `Booking` ghi `courtPriceSnapshot`, `rentalSubtotal`, `totalAmount`; `RentalAllocation` ghi `unitPriceSnapshot`, `lineTotal`. Tổng thuê là tổng của đơn giá từng dòng nhân số lượng. Trong luồng hiện tại, mỗi đơn kéo dài một giờ; không suy rộng công thức này thành tính phí theo số giờ tùy ý.
5. **Thanh toán dựa trên đơn:** SePay, VNPAY và bản ghi thu tiền sử dụng số tiền đã lưu của đơn/lần thanh toán. Thay giá danh mục không tự sửa snapshot.
6. **Sau khi tạo đơn thành công:** frontend chuyển sang trang chi tiết; `BookingDetail` hiển thị số tiền backend trả về. Khách có thể thấy mức mới ở đây, nhưng đó là sau khi đơn đã tạo; không có bước xác nhận chênh lệch trước khi tạo đơn.

## 7. Kết quả chạy bộ test hiện có

Chạy trên mã nguồn local, sử dụng JDK 21 sẵn có:

```powershell
# Thư mục app_backend
$env:JAVA_HOME='C:/Users/ducanh/.jdks/jbr-21.0.11'
./gradlew.bat test --offline --console=plain
```

Kết quả Gradle: **BUILD SUCCESSFUL**.

| Test suite | Số test | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|
| AuthServiceTest | 8 | 0 | 0 | 0 |
| BookingPaymentFlowTest | 6 | 0 | 0 | 0 |
| SepayServiceTest | 17 | 0 | 0 | 0 |
| **Tổng** | **31** | **0** | **0** | **0** |

Kết quả đọc từ `app_backend/build/test-results/test/TEST-*.xml` sau lần chạy. Các test thanh toán có bao phủ checkout, số tiền callback sai, callback lặp, quyền truy cập và một số chuyển trạng thái đơn. **Không có test trực tiếp đổi giá sân/thiết bị đồng thời với tạo đơn; 31 test pass không chứng minh tất cả case trong báo cáo đã pass.** Đây là test với mock ở lớp service, không phải kiểm chứng khóa PostgreSQL bằng giao dịch thật.

Chưa thực hiện: thao tác hai trình duyệt khách/admin; integration test hai transaction đồng thời; kiểm tra production; chuyển tiền thật; thay đổi code hoặc thêm test. Không chạy frontend build vì không sửa frontend và build không xác nhận được các tình huống cạnh tranh giá này.

## 8. Các bước tái hiện cần chạy khi kiểm thử thực tế

1. Chuẩn bị tài khoản khách và admin, một sân còn lịch trống, một loại thiết bị còn đủ số lượng; ghi lại giá ban đầu. Dùng hai phiên đăng nhập riêng.
2. **Giá đổi trước khi đặt:** khách mở form, ghi tổng tiền; admin lưu giá mới; khách giữ nguyên form và bấm đặt. Đối chiếu response tạo đơn, trang chi tiết, snapshot database và số tiền checkout. Thử cả tăng và giảm giá; thử riêng sân và dụng cụ.
3. **Giá đổi sau khi tạo đơn:** tạo đơn ở giá cũ; admin đổi giá; mở checkout và xác nhận số tiền vẫn theo đơn cũ. Với dụng cụ, đối chiếu thêm đơn giá, số lượng và thành tiền từng dòng.
4. **Giá đổi sau khi mở checkout:** mở checkout giá cũ trước; admin đổi giá; hoàn tất giao dịch sandbox. Kiểm tra callback và số tiền đã ghi nhận. Chỉ thử môi trường thanh toán được cho phép.
5. **Đồng thời thật:** dùng điểm đồng bộ trong integration fixture hoặc hai connection database để bảo đảm thứ tự giữ khóa; chạy cả “đặt khóa trước” và “admin khóa trước”. Chỉ bấm gần đồng thời trên hai màn hình không chứng minh được thứ tự transaction.
6. **Nhiều thiết bị:** tạo giỏ có ít nhất hai loại, điều khiển thời điểm cập nhật từng loại và kiểm tra snapshot từng dòng cùng tổng tiền.
7. **Gửi lại yêu cầu:** giữ nguyên requestKey và payload khi gửi lại sau đổi giá; kiểm tra cùng ID đơn và cùng tổng tiền. Đổi payload với cùng key để kiểm tra từ chối.
8. **Lỗi và rollback:** giữ khóa quá thời gian; thử cập nhật admin rollback; thử lịch vừa hết chỗ hoặc thiết bị vừa hết tồn. Kiểm tra không có đơn/dòng thuê/thanh toán dở dang và thông báo hiển thị cho khách.

Đây là danh sách kiểm thử còn cần thực hiện, **không phải các bước đã chạy**.

## 9. Điểm cần quyết định về nghiệp vụ

Hành vi hiện tại là **chốt giá lúc server tạo đơn**, không giữ giá từ lúc khách mở form. Do vậy rủi ro trải nghiệm nằm ở việc khách bấm đặt khi đang nhìn giá cũ, rồi nhận đơn giá mới mà chưa được hỏi lại.

Nếu yêu cầu nghiệp vụ là “khách phải xác nhận đúng giá mình vừa nhìn thấy”, hiện tại **chưa đáp ứng phần phát hiện và xác nhận chênh lệch trước tạo đơn**. Nếu yêu cầu là “dùng giá lúc tạo đơn và giữ nguyên cho tới thanh toán”, cấu trúc snapshot hiện tại hỗ trợ điều đó, nhưng vẫn cần integration/E2E cho các cuộc đua nêu trên. Báo cáo này chỉ ghi nhận khác biệt, không chọn hay triển khai một chính sách mới.

## 10. Nguồn mã đã đối chiếu

- `app_frontend/src/pages/booking/ReservationPage.tsx`: tải dữ liệu, payload, requestKey, gửi yêu cầu và chuyển trang.
- `app_frontend/src/pages/booking/BookingSummaryPanel.tsx`: tính tổng hiển thị theo giá frontend đã tải.
- `app_frontend/src/pages/rentals/RentalPage.tsx`: dùng chung ReservationPage ở chế độ thuê.
- `app_frontend/src/pages/bookings/BookingDetail.tsx`: hiển thị số tiền đơn và mở thanh toán.
- `app_backend/src/main/java/vn/edu/sporthub/dto/BookingRequest.java` và `dto/request/RentalRequest.java`: hợp đồng request không có giá dự kiến.
- `app_backend/src/main/java/vn/edu/sporthub/service/BookingService.java`: transaction, khóa, tạo đơn và replay.
- `app_backend/src/main/java/vn/edu/sporthub/service/CatalogService.java`: cập nhật giá sân/thiết bị và điều kiện cập nhật tồn kho.
- `app_backend/src/main/java/vn/edu/sporthub/repository/CourtRepository.java` và `EquipmentRepository.java`: khóa ghi bi quan.
- `app_backend/src/main/java/vn/edu/sporthub/entity/Booking.java`, `RentalAllocation.java`, `Payment.java`: snapshot và số tiền thu.
- `app_backend/src/main/java/vn/edu/sporthub/service/SepayService.java`, `VnpayService.java`, `PaymentService.java`: checkout, callback và thu tiền.
- `app_backend/src/main/resources/application.yml`: cấu hình lock timeout.
- `app_backend/src/test/java/vn/edu/sporthub/service/BookingPaymentFlowTest.java`, `SepayServiceTest.java`: test hiện có về luồng đơn và thanh toán.
- `app_backend/build/test-results/test/TEST-*.xml`: kết quả chạy test local của lượt kiểm tra.
