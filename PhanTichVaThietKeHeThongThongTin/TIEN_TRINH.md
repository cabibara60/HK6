# TIẾN TRÌNH ĐỀ TÀI TRANG WEB XEM PHIM

> Cập nhật: 20/10/2026, múi giờ Asia/Saigon. Tệp bàn giao cho agent tiếp theo; đọc trước khi sửa báo cáo hoặc làm bài tập bổ sung. Khi người dùng đưa yêu cầu mới, cập nhật tệp này theo kết quả thực tế.

## 1. TRẠNG THÁI VÀ TỆP CHÍNH

- Bài 1 đã có báo cáo **phân tích và thiết kế hệ thống thông tin**. Chưa xây dựng, chạy thử hoặc triển khai website.
- Bản Word do người dùng đổi tên và chỉnh sửa là nguồn chính: `Nguyễn Đức Anh  K24DTCN115.docx` — có **hai dấu cách** giữa `Anh` và `K24DTCN115`.
- Tệp hiện nằm ngay tại thư mục gốc workspace, không còn trong `BaoCao_TrangWebXemPhim/BanCuoi/`.
- Workspace: `D:\Workspace\PersonalProject\HK6\PhanTichVaThietKeHeThongThongTin`.
- Đã kiểm tra trực tiếp nội dung DOCX ngày 20/10/2026: chỉ có UC01, UC02; 11 hình nhúng; 11 tài liệu tham khảo.
- Mốc nhận diện bản Word lúc tạo ghi chú: 620.035 byte; SHA-256 `dd585e40e801ad358a028a5f36f21ff854c16d6f82ee25db78715a63acb3bf69`. Đây là dấu vết phiên bản, không phải điều kiện cấm sửa tệp. Nếu người dùng chỉnh tiếp, đọc lại tệp và cập nhật mốc.
- Các bản cũ, PDF, ảnh nguồn, ảnh kiểm tra và script tạo báo cáo đã được dọn theo yêu cầu. Không có mã nguồn ứng dụng hoặc script dựng báo cáo để tái sử dụng.
- Sau lần bàn giao này, các tệp cần giữ gồm **bản Word cuối và `TIEN_TRINH.md`**.

## 2. CÁC YÊU CẦU NGƯỜI DÙNG ĐÃ CHỐT

1. Tên đề tài: **TRANG WEB XEM PHIM**.
2. Bài 1 chỉ phân tích **đúng hai chức năng**: **Tìm kiếm phim** và **Xem phim**.
3. Các đầu mục bám theo ảnh đề bài; đầu tài liệu có phần thông tin sinh viên, không làm một trang bìa riêng nhiều trường thừa.
4. Thứ tự đầu bài: **Mã SV → Họ tên → Tên đề tài → Chức năng 1 → Chức năng 2**, sau đó đến Chương 1.
5. Dùng **Times New Roman, cỡ 13**, tiêu đề đầu mục viết hoa, trình bày gọn và rõ.
6. **Không có mục lục**.
7. Tài liệu tham khảo phải có nguồn uy tín trên mạng, sách và GitHub phù hợp; dẫn nguồn đầy đủ.
8. Chỉ giữ đầu ra **Word**; tạo PDF khi người dùng yêu cầu. Tệp tiến trình này là ngoại lệ được người dùng yêu cầu riêng.
9. Giữ tên bản Word người dùng đã đặt; không tự đổi tên hoặc khôi phục các bản báo cáo cũ.
10. Người dùng đã nhắc làm nhanh. Ưu tiên thay đổi đúng yêu cầu, kiểm tra trọng tâm, không dựng lại toàn bộ báo cáo nếu chỉ cần sửa một phần.

## 3. ĐIỂM CẦN KIỂM TRA Ở LẦN SỬA TIẾP

**Hai giá trị thông tin sinh viên đang nằm ngược nhãn trong bản Word hiện tại.** Đọc trực tiếp được:

```text
Mã SV: Nguyễn Đức Anh
Họ tên: K24DTCN115
```

Theo nội dung hai giá trị và tên tệp, cách điền phù hợp là:

```text
Mã SV: K24DTCN115
Họ tên: Nguyễn Đức Anh
```

Lần tạo tệp tiến trình này **chưa sửa bản Word**, để giữ nguyên chỉnh sửa của người dùng. Khi được yêu cầu sửa thông tin sinh viên hoặc hoàn thiện lại báo cáo, xử lý điểm này trước và cập nhật trạng thái tại đây.

## 4. SƯỜN BÀI 1 ĐANG SỬ DỤNG

```text
KIỂM TRA BÀI 1: PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG THÔNG TIN
VIẾT CÁC TÀI LIỆU SAU
Thông tin sinh viên và hai chức năng

CHƯƠNG 1: GIỚI THIỆU ĐỀ TÀI VÀ CÔNG NGHỆ SỬ DỤNG
1.1. GIỚI THIỆU ĐỀ TÀI
1.2. CÔNG NGHỆ SỬ DỤNG

CHƯƠNG 2: PHÂN TÍCH HỆ THỐNG
2.1. KHẢO SÁT YÊU CẦU
     Quy tắc nghiệp vụ; yêu cầu phi chức năng
2.2. BIỂU ĐỒ USE CASE
     Cho hệ thống; cho từng chức năng
2.3. KỊCH BẢN
     Cho từng chức năng; luồng chính, thay thế và ngoại lệ
2.4. BIỂU ĐỒ HÀNH ĐỘNG
     Cho từng chức năng
2.5. PHÂN TÍCH LỚP THỰC THỂ
     Cho hệ thống
2.6. BIỂU ĐỒ TRÌNH TỰ
     Cho từng chức năng
2.7. BIỂU ĐỒ TRẠNG THÁI
     Cho từng lớp thực thể

TÀI LIỆU THAM KHẢO
```

Giữ cách gọi **BIỂU ĐỒ HÀNH ĐỘNG** theo ảnh đề bài. Ảnh gốc không còn trong workspace đã dọn; sườn trên được đối chiếu với báo cáo hiện tại và yêu cầu đã chốt trong cuộc trao đổi.

## 5. PHẠM VI NGHIỆP VỤ LÀM NỀN

| Mã | Chức năng | Nội dung đã phân tích |
| --- | --- | --- |
| FR01 / UC01 | Tìm kiếm phim | Tìm theo tên; lọc thể loại và năm; kết hợp tiêu chí; phân trang; xử lý không có kết quả và đầu vào không hợp lệ. |
| FR02 / UC02 | Xem phim | Chọn phim, kiểm tra nguồn, tạo phiên xem, phát, tạm dừng, tua, cập nhật trạng thái và vị trí trong phiên, kết thúc hoặc báo lỗi. |

- Tác nhân: **Người dùng**.
- Danh mục phim và nguồn phát được chuẩn bị sẵn làm dữ liệu đầu vào.
- Phát, tạm dừng, tua và cập nhật phiên là các bước bên trong **UC02**, không tách thành chức năng thứ ba.
- Phiên xem gắn với lượt mở phim hiện tại. Bài 1 chưa thiết kế tiếp tục xem xuyên thiết bị hoặc lịch sử gắn với tài khoản.
- Không tự đưa lại các chức năng đăng ký, đăng nhập, quản trị, bình luận, thanh toán vào Bài 1. Chỉ mở rộng khi đề bài mới hoặc người dùng yêu cầu.
- Các mục tiêu hiệu năng trong báo cáo là yêu cầu đề xuất, chưa được đo bằng phần mềm thực tế.

### QUY TẮC NGHIỆP VỤ

| Mã | Quy tắc cần giữ nhất quán |
| --- | --- |
| BR01 | Chỉ Movie AVAILABLE xuất hiện trong tìm kiếm và được cấp nguồn phát; bộ lọc thể loại dùng Genre ACTIVE. |
| BR02 | Bỏ khoảng trắng thừa ở từ khóa; các tiêu chí kết hợp AND; năm hợp lệ; kích thước trang từ 1 đến 50. |
| BR03 | Mỗi lượt mở phim tạo PlaybackSession riêng, ban đầu CREATED; mã phiên thuộc lượt xem hiện tại. |
| BR04 | Vị trí phát nằm từ 0 đến thời lượng phim; play, pause, ended, error cập nhật trạng thái; tua cập nhật vị trí trong cùng phiên. |
| BR05 | Lỗi nguồn phát được thông báo; thử lại tạo phiên mới; dữ liệu video minh họa tự tạo hoặc được phép sử dụng. |

## 6. CÔNG NGHỆ VÀ KIẾN TRÚC ĐÃ CHỌN

- Giao diện: **React + TypeScript**.
- Máy chủ: **Java 21 + Spring Boot**, REST API.
- Truy cập dữ liệu: **Spring Data JPA**.
- Cơ sở dữ liệu: **PostgreSQL**.
- Phát video: **HTML5 video**, nhận các sự kiện trình phát.
- Docker Compose là phương án hỗ trợ chạy các dịch vụ khi triển khai; hiện chưa triển khai.
- Luồng xử lý: `React → REST Controller → Service → Repository → PostgreSQL`.
- Trình duyệt nhận dữ liệu video trực tiếp từ máy chủ media; API xử lý nghiệp vụ và thông tin phiên.

Bộ công nghệ chính được chọn theo dự án người dùng đã từng làm. Không tự đổi sang MySQL hoặc một bộ công nghệ khác. Chỉ Java được chốt phiên bản 21 trong báo cáo; không suy diễn rằng phiên bản framework hiện tại đã được cố định.

## 7. MÔ HÌNH LỚP VÀ TRẠNG THÁI

| Lớp | Dữ liệu và trách nhiệm chính | Trạng thái |
| --- | --- | --- |
| Movie | movieId, title, synopsis, releaseYear, durationSeconds, posterUrl, mediaUrl; dữ liệu phim và nguồn phát. | AVAILABLE, UNAVAILABLE |
| Genre | genreId, name, description; phân loại và lọc phim. | ACTIVE, INACTIVE |
| PlaybackSession | sessionId kiểu UUID, movieId, positionSeconds, startedAt, endedAt; ghi nhận một lượt xem. | CREATED, PLAYING, PAUSED, ENDED, FAILED |

- Movie – Genre: nhiều–nhiều; bảng nối `movie_genre`, khóa ghép `movie_id, genre_id`.
- `movie_genre` hiện thực quan hệ, không phải lớp miền thứ tư trong bài.
- Movie – PlaybackSession: một–nhiều; mỗi phiên gắn đúng một phim.
- Movie: AVAILABLE ↔ UNAVAILABLE theo tính khả dụng của nguồn.
- Genre: ACTIVE ↔ INACTIVE theo dữ liệu danh mục.
- PlaybackSession: CREATED → PLAYING; PLAYING ↔ PAUSED; PLAYING → ENDED; CREATED, PLAYING hoặc PAUSED → FAILED khi có lỗi phát.
- Thử lại sau FAILED tạo phiên mới; tua không tạo trạng thái mới.
- Không dùng lại mô hình User/WatchProgress hoặc ngưỡng hoàn thành 95% từ bản soạn rộng trước đây; đó không phải nền của bản Word cuối.

### TRUY VẾT GIỮA CÁC MỤC

| Yêu cầu | Kịch bản | Lớp liên quan | Hình liên quan |
| --- | --- | --- | --- |
| FR01 | UC01 | Movie, Genre | 2: Use Case; 4: hành động; 7: trình tự |
| FR02 | UC02 | Movie, PlaybackSession | 3: Use Case; 5: hành động; 8: trình tự |

Hình 1: Use Case toàn hệ thống; Hình 6: lớp thực thể; Hình 9–11: trạng thái Movie, Genre, PlaybackSession. Tổng cộng 11 hình. Khi bổ sung luận điểm, đối chiếu cả quy tắc, kịch bản, lớp và biểu đồ, không chỉ thêm một đoạn văn tách rời mô hình.

## 8. NGUỒN THAM KHẢO ĐANG CÓ

Các URL dưới đây được lấy lại từ chính bản Word. Nguồn đã được tra cứu khi soạn Bài 1; lần tạo tệp tiến trình này không thực hiện xác minh trực tuyến lại. Khi cần trích dẫn mới hoặc thông tin phiên bản, mở nguồn và kiểm tra lại.

| Mã | Nguồn | Dùng để bổ sung luận điểm |
| --- | --- | --- |
| [1] | [Craig Larman — Applying UML and Patterns, ấn bản 3, 2005, ISBN 9780131489066](https://www.pearson.com/en-us/subject-catalog/p/applying-uml-and-patterns-an-introduction-to-object-oriented-analysis-and-design-and-iterative-development/P200000000422/9780131489066) | Yêu cầu, Use Case, mô hình miền, phân tích hướng đối tượng. |
| [2] | [Martin Fowler — UML Distilled, ấn bản 3, 2003, ISBN 9780321193681](https://martinfowler.com/books/uml.html) | Ý nghĩa và cách trình bày các mô hình UML. |
| [3] | [OMG UML 2.5.1](https://www.omg.org/spec/UML/2.5.1) | Kiểm tra ký pháp UML và ý nghĩa các loại biểu đồ. |
| [4] | [Spring — Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/) | REST API và cách tổ chức xử lý yêu cầu. |
| [5] | [React — Using TypeScript](https://react.dev/learn/typescript) | Giao diện React và kiểu dữ liệu. |
| [6] | [Spring Data JPA — JPA Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html) | Truy vấn và truy cập dữ liệu. |
| [7] | [PostgreSQL 18 — Constraints](https://www.postgresql.org/docs/18/ddl-constraints.html) | Khóa chính, khóa ngoại, ràng buộc duy nhất và dữ liệu hợp lệ. |
| [8] | [MDN — HTML video](https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Elements/video) | Trình phát và hành vi video trên trình duyệt. |
| [9] | [Docker Compose](https://docs.docker.com/compose/) | Phương án chạy nhiều dịch vụ khi có yêu cầu triển khai. |
| [10] | [GitHub — spring-guides/gs-rest-service](https://github.com/spring-guides/gs-rest-service) | Mã mẫu REST chính thức. |
| [11] | [GitHub — spring-projects/spring-petclinic](https://github.com/spring-projects/spring-petclinic) | Tham khảo tổ chức ứng dụng Spring; miền nghiệp vụ khác đề tài phim. |

Hai kho GitHub là tài liệu tham khảo, không phải mã nguồn website của người dùng. Không khẳng định đã đọc toàn văn sách khi chỉ kiểm tra trang tác giả hoặc nhà xuất bản. Không dùng nguồn về công nghệ để chứng minh một kết quả hiệu năng chưa được đo.

## 9. CÁCH TIẾP TỤC KHI CÓ BÀI TẬP BỔ SUNG

1. Đọc đề bài mới và bản Word hiện tại; coi chỉnh sửa mới nhất của người dùng là nguồn chính. Không khôi phục nội dung từ trí nhớ nếu khác bản Word.
2. Xác định bài mới là mở rộng Bài 1 hay cần tài liệu riêng. Giữ Bài 1 làm nền; chỉ sửa bản gốc khi yêu cầu có phạm vi đó.
3. Lập bảng ngắn: **yêu cầu mới → nội dung Bài 1 được kế thừa → luận điểm cần bổ sung → mô hình/dữ liệu bị ảnh hưởng → nguồn hoặc cách kiểm chứng**.
4. Ưu tiên đào sâu hai chức năng hiện có: giải thích tiêu chí tìm kiếm, phân trang, dữ liệu rỗng, nguồn video lỗi, chuyển trạng thái phiên, tính nhất quán giữa biểu đồ và kịch bản.
5. Nếu đề mới yêu cầu thiết kế dữ liệu, phát triển từ ba lớp và quan hệ ở mục 7. Nếu cần kiến trúc, phát triển từ các tầng ở mục 6. Đây là hướng kế thừa, chưa phải các đầu việc được người dùng yêu cầu triển khai ngay.
6. Phân biệt rõ **nội dung đã có**, **phương án đề xuất**, **kết quả đã kiểm chứng**. Chỉ ghi đã chạy phần mềm hoặc đạt chỉ tiêu khi có bằng chứng tương ứng.
7. Bổ sung nguồn gần luận điểm; giữ số nguồn cũ khi có thể; nếu thay cách đánh số thì sửa đồng bộ trong bài và danh mục.
8. Với Word: giữ font/cỡ chữ, tiêu đề viết hoa và không có mục lục; kiểm tra phần đã sửa và bố cục bị ảnh hưởng. Nếu không có công cụ dựng lại hình, trích hình nhúng từ DOCX hoặc dựng lại đúng phần cần thay đổi.
9. Sau khi hoàn thành, cập nhật tệp này: ngày, yêu cầu, tệp đầu ra, nội dung mới, điểm còn chờ. Dọn tệp trung gian; không xóa bản người dùng đã sửa hoặc chính tệp tiến trình.

## 10. NHẬT KÝ VÀ ĐIỂM DỪNG

| Ngày | Việc đã làm | Kết quả |
| --- | --- | --- |
| 20/10/2026 | Soạn Bài 1 và thu hẹp theo phản hồi người dùng. | Đúng hai chức năng UC01, UC02; sườn theo ảnh; TNR 13; tiêu đề viết hoa. |
| 20/10/2026 | Bỏ mục lục, người dùng tự đổi tên và chỉnh bản cuối. | Bản Word mang tên `Nguyễn Đức Anh  K24DTCN115.docx`. |
| 20/10/2026 | Dọn tệp theo yêu cầu. | Đã xóa 110 tệp thừa; người dùng sau đó đưa bản Word về thư mục gốc workspace. |
| 20/10/2026 | Tạo `TIEN_TRINH.md`; đọc lại bản Word hiện có. | Ghi nhận phạm vi, mô hình, nguồn, cách kế thừa và điểm thông tin sinh viên đang ngược nhãn. Không sửa DOCX. |

**Điểm dừng hiện tại:** chưa có đề bài bổ sung cụ thể. Chờ yêu cầu mới; không tự thêm chức năng hoặc triển khai website. Khi tiếp tục, kiểm tra nội dung Word mới nhất và lưu ý hai trường thông tin sinh viên ở mục 3.
