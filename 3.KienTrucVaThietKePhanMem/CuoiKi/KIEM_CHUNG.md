# Kiểm chứng hồ sơ thiết kế

Ngày thực hiện: 17/11/2026. Project: `hk6`. Môi trường: Windows local.

## Kết quả đã kiểm tra

| Hạng mục | Kết quả |
| --- | --- |
| Cài Humanizer sau phê duyệt | Thành công; nội dung phiên bản 4.0.0, commit b48c832f0f809c1b5658edbb838c2521b72f2413 |
| DOCX | Mở được bằng python-docx và Microsoft Word; Word phân trang 33 trang |
| Mục lục Word | Đã cập nhật field và số trang; không còn nội dung nhắc cập nhật |
| PDF | 33 trang A4; 39 dấu trang điều hướng; phông Times New Roman nhúng |
| Nội dung hai định dạng | Tiêu đề các phần khớp trang; đủ FR01–FR10, BR01–BR10, TC01–TC18 |
| Bảng/hình | 23 bảng trong DOCX; 10 hình nhúng; 10 nguồn SVG hợp lệ |
| Hình thức PDF | Dựng PNG tất cả 33 trang, xem toàn bộ bản thu nhỏ và các trang có bảng/sơ đồ/giao diện cần kiểm tra chi tiết |
| Biên trang PDF | Không phát hiện text span vượt biên trang; không có trang trắng |
| Công cụ tạo tài liệu | Bốn tệp Python kiểm tra cú pháp thành công; kiểm tra đầu ra bằng verify_artifacts.py đạt |
| Thay đổi repository | Chỉ thêm nội dung trong 3.KienTrucVaThietKePhanMem/CuoiKi; không sửa các bài cũ; không commit/push |

## Rà soát thiết kế

Đã đối chiếu quy tắc nghiệp vụ với trạng thái lịch, cấu trúc dữ liệu, API và thao tác FE. Những điểm trọng tâm gồm: kiểm tra chủ xe/lịch ở BE; khóa xe và slot trong transaction; giữ lịch cũ khi đổi thất bại; version khi nhân viên thao tác đồng thời; xử lý yêu cầu tạo lặp; ảnh chụp giá dịch vụ; phân công kỹ thuật viên; thời gian lưu UTC và hiển thị giờ Việt Nam.

Kiểm tra bảo mật ở mức thiết kế bao gồm BOLA/IDOR, SQL injection, XSS, CSRF, kiểm soát vai trò, DTO giới hạn trường, giới hạn đầu vào và dữ liệu nhạy cảm trong log. Tài liệu không chứa credential của dự án. Các công cụ tạo tài liệu dùng đường dẫn cục bộ xác định và không có thao tác xóa/cache cleanup.

## Giới hạn xác minh

Đây là báo cáo thiết kế, chưa có ứng dụng BE/FE triển khai. 18 ca kiểm thử là kế hoạch, chưa chạy trên hệ thống. Chưa đo hiệu năng, chưa kiểm thử tải hoặc chứng minh khóa DB trên mã nguồn thật; các mục tiêu p95 trong báo cáo là tiêu chí dự kiến.

Renderer chuẩn `render_docx.py` không chạy vì môi trường thiếu pdf2image. Microsoft Word cập nhật được mục lục và phân trang, nhưng thao tác ExportAsFixedFormat bị treo; phiên export do tác vụ tạo ra đã được dừng. PDF cuối cùng được dựng bằng MuPDF từ cùng BaoCao.md và bộ hình. Đã xác nhận Word và PDF đều có 33 trang, các tiêu đề chính xuất hiện cùng trang. Kiểm tra hình ảnh được thực hiện trên PDF này, không tuyên bố hai bản có tọa độ từng dòng giống hệt nhau.

Không tìm thấy đề cuối kỳ riêng trong tài liệu đã cung cấp. Danh tính sinh viên, mã sinh viên và giảng viên được đối chiếu với bài thực hành/bài giảng hiện có. Giả định nghiệp vụ và lựa chọn công nghệ được phân biệt với yêu cầu học phần trong báo cáo.

## Lệnh kiểm tra chính

```powershell
python tools/draw_assets.py
python tools/build_report.py
powershell -NoProfile -ExecutionPolicy Bypass -File tools/export_word.ps1
python tools/build_pdf.py
python tools/verify_artifacts.py
```

Các bằng chứng máy đọc được ở `.work/verification.json`, `.work/word-pages.json` và `.work/layout.json`; ảnh xem trước ở `.work/render/`. Thư mục này được giữ nguyên trên máy và không đưa vào Git.

## Cập nhật phân công nhóm

Theo yêu cầu nhóm bốn người, đã thêm một trang phân công sau mục lục và cập nhật bìa/footer thành báo cáo nhóm. Nguyễn Đức Anh được phân công 40%; ba thành viên còn lại 20% mỗi người. Kiểm tra tự động xác nhận bốn dòng, đúng người phụ trách 40%, tổng tỷ lệ 100%, và ghi rõ phân công dự kiến. Word/PDF đã cập nhật mục lục, cùng 33 trang, 23 bảng và 10 hình; các tiêu đề vẫn khớp trang. Chưa có tên/MSSV của ba thành viên còn lại nên giữ nhãn Thành viên 2–4.
