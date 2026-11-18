# Báo cáo cuối kỳ — Hệ thống đặt lịch sửa chữa xe

Nhóm thực hiện: 04 thành viên. Nguyễn Đức Anh — K24DTCN115 phụ trách tổng hợp. Môn học: Kiến trúc và Thiết kế phần mềm. Giảng viên: ThS. Lâm Duy Quý.

## Tệp bàn giao

- `K24DTCN115_NguyenDucAnh_BaoCaoCuoiKy_DatLichSuaChuaXe.docx`: bản Word có mục lục và số trang, chỉnh sửa được.
- `K24DTCN115_NguyenDucAnh_BaoCaoCuoiKy_DatLichSuaChuaXe.pdf`: bản PDF 33 trang để đọc/in, có dấu trang điều hướng.
- `BaoCao.md`: nội dung nguồn của hai bản trên.
- `assets/`: 10 hình PNG và 10 bản SVG chỉnh sửa được.
- `KIEM_CHUNG.md`: phạm vi, kết quả kiểm tra tài liệu và giới hạn xác minh.
- `tools/`: công cụ tạo lại hình, Word, PDF và kiểm tra đầu ra.

Đây là **hồ sơ thiết kế BE và FE**, chưa phải mã nguồn ứng dụng đã chạy. Nội dung có yêu cầu, kiến trúc phân lớp, DI, bốn mẫu thiết kế theo bài 3, mô hình dữ liệu, API, bảo mật, ba thiết kế giao diện và 18 ca kiểm thử dự kiến. Các ca đó chưa được thực thi trên ứng dụng.

Tài liệu tham khảo lấy từ B1.pdf, B2.pdf, B3.1.pdf, ba bài thực hành Word và đề giữa kỳ nằm ở thư mục môn học. Chưa có đề cuối kỳ riêng trong nguồn được cung cấp. Quy mô một gara/bốn khoang, ô 30 phút và hạn đổi/hủy hai giờ là giả định thiết kế, cần điều chỉnh nếu giảng viên cung cấp yêu cầu khác.

## Tạo lại tài liệu trên Windows

Từ thư mục `CuoiKi`, với Python và các thư viện trong `tools/requirements.txt`:

```powershell
python tools/draw_assets.py
python tools/build_report.py
powershell -NoProfile -ExecutionPolicy Bypass -File tools/export_word.ps1
python tools/build_pdf.py
python tools/verify_artifacts.py
```

`export_word.ps1` dùng Microsoft Word đang cài trên máy để cập nhật mục lục, phân trang và lưu bản Word; mặc định không xuất PDF. Bộ xuất PDF tích hợp của Word đã bị treo trong phiên làm việc này. `build_pdf.py` dựng PDF riêng từ cùng Markdown và bộ hình bằng MuPDF; hai bản đã được đối chiếu đủ 33 trang và các mục tương ứng, nhưng không cam kết vị trí từng dòng giống nhau tuyệt đối.

Các công cụ sử dụng phông Times New Roman/Arial tại `C:/Windows/Fonts`. Khi chạy trên hệ điều hành khác cần đổi đường dẫn phông. Dữ liệu trích xuất, ảnh xem trước và log nằm trong `.work/`, đã được loại khỏi Git. Không có thao tác tự dọn cache.

## Humanizer

Đã cài `blader/humanizer`, phiên bản nội dung 4.0.0, từ commit `b48c832f0f809c1b5658edbb838c2521b72f2413` sau khi người dùng duyệt. Skill nằm trong thư mục skill cá nhân của Codex, không thuộc mã nguồn môn học. Bản thảo dùng văn phong tiếng Việt học thuật, giữ nguyên thuật ngữ kỹ thuật và phân biệt giả định với kết quả thực tế.

## Phân công nhóm

Phân công dự kiến: Nguyễn Đức Anh 40% (Chương 2, Chương 4, mở đầu, kết luận và tổng hợp); Thành viên 2 20% (Chương 1, mục 6.2–6.3); Thành viên 3 20% (Chương 3, mục 6.1); Thành viên 4 20% (Chương 5). Bảng chi tiết nằm ở trang 3 của Word/PDF. Cần bổ sung họ tên/MSSV của ba thành viên còn lại; tỷ lệ là kế hoạch phân công, chưa phải xác nhận đóng góp thực tế.
