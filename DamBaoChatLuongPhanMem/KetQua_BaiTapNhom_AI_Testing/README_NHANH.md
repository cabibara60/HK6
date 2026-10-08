# Bộ bài tập nhóm: Ứng dụng AI trong sinh dữ liệu kiểm thử

Ngày tổng hợp: 08/10/2026. Nhóm 5 người. Tên tạm: Tôi, Thành viên 1, Thành viên 2, Thành viên 3, Thành viên 4.

## Nhận bài từ GitHub

Bạn có thể mở và chỉnh sửa trực tiếp các thư mục `01_BaoCao`, `02_TestCase`, `03_Review`, `04_DuLieu_AI`, `05_MinhChung`, `06_CaNhan`, `08_TrinhBay` trên repository. Hoặc tải [gói nộp bài ZIP](09_Nop_Bai/AI_Testing_JuiceShop_Nhom5_2026-10-08.zip), giải nén rồi mở thư mục `SQA_AI_Testing_Nhom5`. Source Juice Shop, `07_CongCu`, runtime, bản sao log thô và `_work` chỉ giữ ở máy làm việc. Các log được phép đưa lên Git đã dùng bản che trường phiên đăng nhập trong gói nộp; file kiểm tra bố cục và kiểm tra archive vẫn bị bỏ qua.

SHA-256 của ZIP: `33daa25e34d29fe5694e813fe121fc7fe3550edf9c020c9e20469482a627edda`.

## Mở và chỉnh sửa

- Báo cáo chung: `01_BaoCao/Tôi_BaoCaoNhom.docx`.
- Kế hoạch kiểm thử và SRS bổ sung: hai file Word còn lại trong `01_BaoCao`.
- 120 test case và tổng hợp kết quả: `02_TestCase/Tôi_TongHop_TestCase_5ThanhVien.xlsx`.
- Checklist và biên bản review: `03_Review/Tôi_Review_Nhom_Va_CaNhan.xlsx`.
- Mỗi người lấy 1 báo cáo Word và 1 bảng test case Excel trong `06_CaNhan`, có đúng 24 ca/người (16 API + 8 UI).
- Slide trình bày: `08_TrinhBay/Tôi_Slide_Nhom_AI_Testing.pptx` (12 slide có ghi chú diễn giả).
- Dữ liệu AI, dữ liệu theo quy tắc và nhật ký prompt: `04_DuLieu_AI`.
- Kết quả thực thi, log đã che trường phiên đăng nhập và 40 ảnh UI: `05_MinhChung`.

Các file đều chỉnh sửa được. Trước khi nộp, thay tên tạm, mã sinh viên, thông tin lớp và người phụ trách bằng thông tin thực; từng thành viên cần kiểm tra và hiểu các ca mình nhận. Người mang nhãn Tôi nhận thêm việc tích hợp báo cáo, kế hoạch, SRS và slide. Giữ ID test case khi đổi tên để bảo toàn liên kết minh chứng.

## Source và môi trường

Source chính thức: https://github.com/juice-shop/juice-shop . Phiên bản v20.2.0; commit 5658473cf8814459bf89000ce373b20ed0b4eb37. Bản clone đầy đủ nằm ngoài ZIP tại `KetQua_BaiTapNhom_AI_Testing/source`. Công cụ tạo tài liệu và chạy kiểm thử nằm tại `07_CongCu`; không đóng gói node_modules và runtime vào gói nộp.

Kiểm thử thực hiện trên ứng dụng cục bộ tại http://127.0.0.1:3000, Node.js 24 trên Windows và Microsoft Edge headless. Dữ liệu dùng tài khoản giả với miền example.com. Juice Shop là ứng dụng cố ý chứa lỗi để phục vụ đào tạo; các phát hiện được so với yêu cầu chất lượng bổ sung của bài tập, không coi là yêu cầu sửa upstream.

## Số liệu đã kiểm tra

120 ca: 97 Pass, 23 Fail, không có ca chưa chạy. API: 80 ca (57 Pass, 23 Fail). UI: 40 ca Pass, có ảnh. Bổ sung 15 unit test Pass, tính riêng. 20 yêu cầu có truy vết; 10 nhóm lỗi; 124 dòng review. Mỗi thành viên nhận đúng 24 ca.

Thực nghiệm dữ liệu: 60 mẫu AI và 60 mẫu theo quy tắc với cùng cấu trúc tình huống. Oracle match: AI 41/60; quy tắc 42/60. Không kết luận AI tốt hơn: cả hai tập sinh trong một phiên Codex, không đo thời gian sinh dữ liệu hoặc chất lượng của model độc lập. HTTP chấp nhận không đồng nghĩa dữ liệu đúng SRS. Độ trễ request không phải tốc độ sinh dữ liệu.

Các tài liệu Word đã render và kiểm tra bố cục; slide đã xuất để kiểm tra; các workbook đã mở và kiểm tra cấu trúc, số lượng, công thức. Các file PDF và ảnh kiểm tra bố cục nằm tại `_work/QA_Office` trong workspace, không thuộc bộ nộp. 19 file tài liệu gốc được kiểm tra SHA-256 và không bị thay đổi.

## Tính toàn vẹn và minh chứng

`package_manifest.json` ghi SHA-256 của từng file trong ZIP; `package_verification.json` bên cạnh ZIP ghi kết quả kiểm tra lại archive. Log API/AI/UI trong ZIP đã được che mật khẩu, token, cookie và câu trả lời bảo mật/captcha. Bộ dữ liệu thử là dữ liệu giả cố ý chứa cả giá trị hợp lệ và không hợp lệ, vẫn được giữ để người đọc hiểu tình huống. Các nguồn thô và môi trường chạy không bị thay đổi. Đường dẫn minh chứng trong bảng ca được giữ tương đối để tra bằng ID.

Các kết quả Pass/Fail là kết quả phiên thực thi đã ghi trong JSON; không tự đổi Fail thành Pass khi chỉnh tài liệu. Cần chạy lại nếu đổi dữ liệu, oracle hoặc phiên bản source. Báo cáo và slide đã trình bày giới hạn của thực nghiệm và ghi nhận 23 ca Fail.
