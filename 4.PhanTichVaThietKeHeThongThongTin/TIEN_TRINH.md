# TIẾN TRÌNH ĐỀ TÀI TRANG WEB XEM PHIM

> Cập nhật: 27/10/2026, múi giờ Asia/Saigon. Tệp bàn giao cho agent tiếp theo; đọc trước khi sửa báo cáo hoặc làm bài tập bổ sung. Khi người dùng đưa yêu cầu mới, cập nhật tệp này theo kết quả thực tế.

## 1. TRẠNG THÁI VÀ TỆP CHÍNH

- Bài 1 đã có báo cáo **phân tích và thiết kế hệ thống thông tin**. Chưa xây dựng, chạy thử hoặc triển khai website.
- **Bài 2 đã hoàn thành:** `N02 Nguyễn Đức Anh.docx`, sao chép Bài 1 và bổ sung Chương 3. Đây là bản đầy đủ mới nhất để làm nền cho bài tiếp theo. Bài 1 được giữ nguyên làm bản gốc.
- Bản Word do người dùng đổi tên và chỉnh sửa là nguồn chính: `Nguyễn Đức Anh  K24DTCN115.docx` — có **hai dấu cách** giữa `Anh` và `K24DTCN115`.
- Tệp hiện nằm ngay tại thư mục gốc workspace, không còn trong `BaoCao_TrangWebXemPhim/BanCuoi/`.
- Workspace: `D:\Workspace\PersonalProject\HK6\PhanTichVaThietKeHeThongThongTin`.
- Đã kiểm tra trực tiếp nội dung DOCX ngày 20/10/2026: chỉ có UC01, UC02; 11 hình nhúng; 11 tài liệu tham khảo.
- Mốc nhận diện bản Word lúc tạo ghi chú: 620.035 byte; SHA-256 `dd585e40e801ad358a028a5f36f21ff854c16d6f82ee25db78715a63acb3bf69`. Đây là dấu vết phiên bản, không phải điều kiện cấm sửa tệp. Nếu người dùng chỉnh tiếp, đọc lại tệp và cập nhật mốc.
- Các bản cũ, PDF, ảnh nguồn, ảnh kiểm tra và script tạo báo cáo đã được dọn theo yêu cầu. Không có mã nguồn ứng dụng hoặc script dựng báo cáo để tái sử dụng.
- Các tệp cần giữ hiện tại gồm **Word Bài 1, Word Bài 2 và `TIEN_TRINH.md`**. PDF, hình nguồn, ảnh kiểm tra và script dựng Bài 2 chỉ dùng tạm, không phải đầu ra cần giữ.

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

## 3. THÔNG TIN SINH VIÊN VÀ TRẠNG THÁI HIỆU CHỈNH

**Bài 1 còn giữ nguyên hai giá trị ngược nhãn; Bài 2 đã sửa đúng.** Đọc trực tiếp Bài 1 được:

```text
Mã SV: Nguyễn Đức Anh
Họ tên: K24DTCN115
```

Theo nội dung hai giá trị và tên tệp, cách điền phù hợp là:

```text
Mã SV: K24DTCN115
Họ tên: Nguyễn Đức Anh
```

Ngày 27/10/2026 đã sửa trong `N02 Nguyễn Đức Anh.docx`: **Mã SV: K24DTCN115; Họ tên: Nguyễn Đức Anh**. Bản Bài 1 không bị sửa. Khi tiếp tục Bài 2, không báo lại rằng bản này còn ngược nhãn; đọc tệp thực tế nếu người dùng chỉnh thêm.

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

| 27/10/2026 | Sao chép Bài 1, chỉnh đẹp phần đầu và bổ sung thiết kế hệ thống theo ảnh Bài 2. | `N02 Nguyễn Đức Anh.docx`: 33 trang, 20 hình nhúng, 15 tài liệu tham khảo; đủ 3.1–3.6; không mục lục; chỉ UC01, UC02. |
| 27/10/2026 | Kiểm tra bản xuất Word và bố cục toàn bộ tài liệu. | Times New Roman 13; 59 tiêu đề viết hoa; không có chữ vượt lề kiểm tra; nội dung Chương 1–2 và các bảng được giữ; SHA-256 Bài 1 không đổi. |

**Điểm dừng hiện tại:** Bài 2 đã hoàn thành. Chưa có yêu cầu Bài 3. Đọc **bản Bài 2** làm nền nếu người dùng yêu cầu bổ sung tiếp; giữ bản Bài 1 nguyên trạng. Chỉ có tài liệu phân tích/thiết kế, chưa có ứng dụng chạy thực tế.

## 11. BÀI 2 — NỘI DUNG ĐÃ BỔ SUNG NGÀY 27/10/2026

### TỆP VÀ KẾT QUẢ KIỂM TRA

- Tệp: `N02 Nguyễn Đức Anh.docx`, ngay tại gốc workspace; tên theo mẫu N02 + họ tên trong ảnh đề bài.
- Bản đã kiểm tra: **33 trang**, **20 hình nhúng**, **15 liên kết tài liệu tham khảo**, Times New Roman 13; không có mục lục.
- SHA-256 lúc bàn giao: `bfd5cfa9d9491ee25ea052eb3335ae2eea8ad00c95035ad21c56f7200969ee1a`. Nếu người dùng chỉnh tiếp, đọc bản mới và cập nhật dấu vết này; không khôi phục bản cũ theo hash.
- Bản Bài 1 giữ SHA-256 ở mục 1. Đã so sánh nội dung đoạn văn và các ô bảng Chương 1–2; chỉ chỉnh trình bày trong bản sao.
- Phần đầu đổi sang Bài 2, sửa đúng thông tin sinh viên; cân lại độ rộng cột, khoảng cách và màu đầu bảng.
- Đã xuất bằng Microsoft Word để kiểm tra, dựng ảnh trang và xem toàn bộ các bảng ảnh tổng hợp. Script `render_docx.py` không xuất được do thiếu LibreOffice trong môi trường; dùng Word và PyMuPDF làm phương án kiểm tra. PDF chỉ là tệp tạm và không bàn giao.

### SƯỜN CHƯƠNG 3 ĐÚNG THEO ĐỀ

| Mục | Nội dung đã có |
| --- | --- |
| 3.1. KỊCH BẢN VÀ GIAO DIỆN THIẾT KẾ | Hai mẫu giao diện và hai kịch bản thiết kế, tương ứng UC01 và UC02; trạng thái giao diện, kiểm tra đầu vào, lỗi và phân trang. |
| 3.2. THIẾT KẾ LỚP CHO HỆ THỐNG | Đặc tả chi tiết lớp thực thể, Controller, Service, Repository và DTO; hai sơ đồ lớp để giữ nhãn đọc được. |
| 3.3. THIẾT KẾ CƠ SỞ DỮ LIỆU CHO HỆ THỐNG | ERD bốn bảng, từ điển dữ liệu, PK/FK/UNIQUE/CHECK, chỉ mục, chuẩn hóa và xử lý cập nhật nhất quán. |
| 3.4. BIỂU ĐỒ TRÌNH TỰ THIẾT KẾ | Hai sơ đồ cho hai chức năng; hợp đồng API, mã phản hồi và đồng bộ phiên. |
| 3.5. BIỂU ĐỒ THÀNH PHẦN CHO HỆ THỐNG | React SPA, Catalog API, Playback API, Persistence và Media delivery. |
| 3.6. BIỂU ĐỒ TRIỂN KHAI CHO HỆ THỐNG | Trình duyệt và một Linux VM với các container proxy, app, database, media; cổng, volume và đường truyền dữ liệu. |

### QUYẾT ĐỊNH THIẾT KẾ ĐỂ KẾ THỪA

1. Vẫn ba lớp miền **Movie, Genre, PlaybackSession**; bảng `movie_genre` hiện thực quan hệ nhiều–nhiều. Controller, Service, Repository và DTO là lớp thiết kế hỗ trợ, không phải chức năng mới.
2. API tìm kiếm mặc định `page=0, size=6`; giữ giới hạn size 1–50. Thứ tự ổn định theo `release_year DESC, movie_id DESC`. Bộ lọc kết hợp AND; chỉ trả Movie AVAILABLE và dùng Genre ACTIVE.
3. PlaybackSession bổ sung `ownerKeyHash`, `lastEventSeq`, `version`. Mã hóa tên cột tương ứng `owner_key_hash`, `last_event_seq`, `version`.
4. Tạo phiên sinh khóa ngẫu nhiên 32 byte, trả `playbackKey` một lần; chỉ lưu SHA-256 của khóa. Giao diện giữ khóa trong tab và gửi qua `X-Playback-Key`; không có chức năng tài khoản mới.
5. Sự kiện PLAY, PAUSE, SEEK, ENDED, ERROR cập nhật đúng năm trạng thái ở Bài 1. SEEK chỉ đổi vị trí. ENDED/FAILED là terminal; thử lại tạo phiên khác. Sự kiện cũ/trùng được trả trạng thái đã lưu.
6. `eventSeq` tăng dần; JPA `@Version` phát hiện cập nhật đồng thời. Xung đột trả 409; giao diện đọc lại trạng thái và đồng bộ. Đây là thiết kế, chưa có kiểm thử ứng dụng thực tế.
7. `position_seconds >= 0` kiểm tra tại DB; giới hạn trên theo thời lượng Movie được kiểm tra trong Service/transaction, không dùng CHECK tham chiếu sang bảng khác.
8. Các thời điểm dùng Java Instant và PostgreSQL timestamptz. `ended_at` chỉ có khi ENDED hoặc FAILED.
9. Catalog API, Playback API và Persistence cùng đóng gói trong một ứng dụng Spring Boot. Không tự diễn giải chúng thành nhiều microservice bắt buộc.
10. Nginx proxy công khai HTTPS 443; `/api` → app:8080; `/media` → media:80; app → PostgreSQL:5432 nội bộ. Media được phục vụ ngoài Controller Java, hỗ trợ HTTP Range. Volume dữ liệu bền vững, video gắn chỉ đọc.

### CÁC THAO TÁC API ĐÃ ĐẶC TẢ

| API | Thuộc chức năng |
| --- | --- |
| GET `/api/genres` | Dữ liệu bộ lọc của UC01. |
| GET `/api/movies` | Tìm kiếm/phân trang UC01. |
| POST `/api/movies/{id}/playback` | Tạo phiên UC02. |
| GET `/api/playback/{id}` | Đọc/đồng bộ trạng thái UC02, cần khóa phiên. |
| PUT `/api/playback/{id}/state` | Gửi sự kiện UC02, cần khóa phiên. |

Không đếm mỗi endpoint thành một chức năng độc lập. Mã 400: đầu vào sai; 403: khóa phiên sai; 404: không có phim/phiên; 409: phim không khả dụng, chuyển trạng thái cấm hoặc ghi đồng thời; 500: lỗi máy chủ.

### HÌNH VÀ NGUỒN MỚI

- Hình 1–11 giữ từ Bài 1. Hình 12–13: hai giao diện; Hình 14–15: lớp thiết kế; Hình 16: ERD; Hình 17–18: trình tự thiết kế; Hình 19: thành phần; Hình 20: triển khai.
- [12] [Jakarta Persistence 3.2 — Version](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/version): thuộc tính phiên bản và cập nhật lạc quan.
- [13] [MDN — HTTP range requests](https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Range_requests): media, tua và phản hồi từng phần.
- [14] [OWASP — REST Security Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/REST_Security_Cheat_Sheet.html): HTTPS, kiểm tra đầu vào và bảo vệ API.
- [15] [Spring Data JPA — Specifications](https://docs.spring.io/spring-data/jpa/reference/jpa/specifications.html): ghép điều kiện tìm kiếm.

Nguồn mới được đối chiếu ngày 27/10/2026; nguồn cũ giữ mã [1]–[11]. Tất cả sơ đồ, mô phỏng giao diện và thông số riêng của đề tài là phương án thiết kế. Không khẳng định đã chạy Docker, tạo cơ sở dữ liệu, triển khai API, đạt hiệu năng hoặc gửi tài liệu qua email.


### CẬP NHẬT ĐỊNH DẠNG VÀ RÚT GỌN GIAO DIỆN — 27/10/2026

- Bản cuối vẫn là `N02 Nguyễn Đức Anh.docx`; Bài 1 được giữ nguyên.
- Đã bỏ nội dung header, giữ số trang ở footer; giãn dòng 1,15 và giữ Times New Roman cỡ 13.
- Các bảng dùng Table Grid, nền trắng, chữ và đường viền đen; không tô màu trang trí.
- Mục 3.1.1 chỉ mô tả ngắn form tìm kiếm, danh sách kết quả, thông báo, thông tin phim và trình phát video; bỏ hai hình giao diện và hai bảng nằm trong phần đó. Chưa thiết kế giao diện chi tiết, sẽ bổ sung ở bài sau theo yêu cầu mới nhất.
- Phạm vi vẫn đúng hai chức năng Tìm kiếm phim và Xem phim; các phần thiết kế còn lại và 15 tài liệu tham khảo được giữ.
- Kiểm tra bản dựng Microsoft Word: 32 trang, 18 hình và 18 chú thích đánh số liên tục, 21 bảng; không còn trang trắng. Đã xem ảnh của toàn bộ 32 trang.
- Chỉ giữ hai file Word và file tiến trình; đã xóa các bản kiểm tra tạm.
- SHA-256 Bài 2 sau cập nhật: `a07d00c297824df75756cf4293a398ed13aec663f8a64c2eafc7dedb6ae1251d`.


### TÁCH BẢNG VÀ RÚT GỌN DIỄN GIẢI — 27/10/2026

- Chỉnh trên bản người dùng vừa lưu, SHA-256 đầu vào: `fa850415154e4467a3c0e02d338fae1b2e9da41f7db45a7633beb08de3c699c0`. Không dựng lại từ bản cũ.
- Tách 7 bảng có các nhóm tiêu đề độc lập thành các bảng riêng, chèn khoảng cách 8 pt; tổng 28 bảng. Nội dung và định dạng từng hàng bảng giữ nguyên.
- Rút gọn 12 đoạn diễn giải ngoài bảng trong Chương 3, bỏ phần lặp và ví dụ dài; giữ nội dung bảng, hình, tài liệu tham khảo và các chỉnh sửa khác của người dùng.
- Khoảng cách từ bảng đến đoạn văn kế tiếp tối thiểu 6 pt. Giữ font, giãn dòng, tiêu đề, số trang, phạm vi hai chức năng.
- Kiểm tra ZIP: chỉ word/document.xml thay đổi; toàn bộ thành phần khác giữ nguyên byte. Đối chiếu XML xác nhận toàn bộ hàng bảng không đổi và còn 18 hình.
- Render bằng Microsoft Word và xem toàn bộ 32 trang; không có trang trắng. Bài 1 giữ nguyên. Đã xóa các bản kiểm tra tạm.
- SHA-256 bản cuối: `3f32c99722923d67744f07b4ecb890f8c4530c7924a6b93c579705ce1f320174`.


### RÚT GỌN VÀ ÁP DỤNG FORMAT FILE LTM — 27/10/2026

- Bản hiện hành do người dùng đổi tên: `N02 Nguyễn Đức Anh - K24DTCN115.docx`. SHA-256 đầu vào: `02d399c106f2c7e31bb1ee0c9358a9ebeed032ff8c8864777175bc459e7e3ec0`. Dùng tên mới này cho lần sau.
- Mẫu định dạng: `D:/ducanhnguyeny2k_ggd/My Drive/PTIT/HK5/Cần đi in/K24DTCN115_Nguyễn Đức Anh - LTM.docx`; chỉ đọc.
- A4, lề bốn phía 2,54 cm, khoảng cách header/footer 1,249 cm; Times New Roman 13, giãn dòng 1,5; đoạn văn căn đều, không thụt đầu dòng đáng kể theo mẫu.
- Bảng dùng đường viền mẫu, nền trắng; tiêu đề căn giữa, nội dung dài căn trái; đoạn trong ô giãn 1,5, cách sau 8 pt. Giữ khoảng cách giữa bảng.
- Rút mô tả lặp và phần triển khai quá chi tiết: lượng chữ tách bằng khoảng trắng từ 5.664 xuống 4.000, giảm 29,4%.
- Giữ 28 bảng, 18 sơ đồ, đầu mục, chú thích và 15 tài liệu tham khảo. Đối chiếu thông tin sinh viên, các bảng Bài 1, ảnh nhúng, header/footer; giữ nguyên nội dung.
- Co hình theo tỷ lệ và bỏ ngắt trang cứng ở nhiều mục. Word render 31 trang; số trang giảm ít vì giãn dòng 1,5 theo mẫu và giữ đủ sơ đồ. Đã xem toàn bộ trang, không có trang trắng.
- Bài 1 nguyên vẹn. SHA-256 bản cuối: `7773173250e5f5be90e071a59458afd74ad48109fe1891f18e832f36101f1aa0`. Đã dọn bản kiểm tra tạm.

### TIẾP TỤC DEMO VÀ SỬA GIAO DIỆN — 28/10/2026

- Đã nối tiếp chat `Hoàn thiện báo cáo web xem phim` (01a15990-a946-7a10-9baa-1cc63d69171d). Yêu cầu gần nhất: giữ giao diện repo mẫu, dùng thanh tìm kiếm phía trên, project đơn giản, đúng entity trong Word và chỉ một video demo.
- Project tại `movie-theater`; React + TypeScript, backend Java/Spring Boot, PostgreSQL. Ba entity hiện có: Movie, Genre, PlaybackSession. Lượt này chỉ sửa frontend, tài nguyên logo và tài liệu hướng dẫn.
- Header dùng logo từ truong210120/rophim; chỉ còn một ô tìm tên phim. Header và bộ lọc thể loại/năm dùng chung trạng thái. Xóa bộ lọc hoặc về trang chủ xóa cả từ khóa.
- Thay banner chữ giới thiệu tự thiết kế bằng banner phim nổi bật theo bố cục mẫu, lấy dữ liệu từ API; nút phát mở trang xem hiện có. Đây là bản điều chỉnh cho phạm vi bài tập, chưa phải bản sao toàn bộ frontend Next.js của repo mẫu.
- Đã kiểm tra: TypeScript/Vite build thành công; tìm `mùa hạ` trả một phim; reset xóa từ khóa; kết hợp `mùa hạ` + Phiêu lưu + 2026 trả đúng `Đi qua mùa hạ`; banner mở video 30 giây, video phát với trạng thái `Đang phát`.
- Kiểm tra viewport 390x844: một ô từ khóa, không tràn ngang. Đã trả viewport về mặc định sau kiểm tra.
- Docker Compose: db và backend healthy, web running. Địa chỉ hiện tại: http://localhost:8088. Trang trả HTTP 200; video hỗ trợ Range, phản hồi HTTP 206 cho bytes 0-1023, đúng 1024 byte. Để lại ba container demo đang chạy.
- Hai file Word được giữ nguyên trong lượt này. SHA-256 `Nguyễn Đức Anh  K24DTCN115.docx`: DD585E40E801AD358A028A5F36F21FF854C16D6F82EE25DB78715A63ACB3BF69. SHA-256 `N02 Nguyễn Đức Anh - K24DTCN115.docx`: 7773173250E5F5BE90E071A59458AFD74AD48109FE1891F18E832F36101F1AA0.
- Đã cập nhật README và THIRD_PARTY của demo. Không commit/push; không chạy lại toàn bộ bộ kiểm thử backend, vì không sửa backend trong lượt này.
