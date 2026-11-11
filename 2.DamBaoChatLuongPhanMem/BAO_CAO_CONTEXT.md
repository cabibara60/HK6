# Ngữ cảnh báo cáo nhóm 13

## Trạng thái mới nhất: sửa nội dung chung và dấu chấm tiêu đề (03/11/2026)

- Người dùng đã duyệt nội dung thay thế ở phần mở đầu công việc chung, mục Nguồn gốc và lý do lựa chọn hệ thống, đầu Phần 2 và kết luận; đồng thời yêu cầu tiêu đề dạng 1.6. Tiêu đề.
- Đã cập nhật trực tiếp báo cáo chuẩn Nhom13_BaoCaoNhom.docx trong báo cáo - final. Mở đầu trình bày công việc chung của nhóm; lý do chọn hệ thống gắn với học phần, phân vùng tương đương, giá trị biên và đề tài AI.
- Đã bỏ các câu nhãn tạm/bốn thành viên còn lại; tên và MSSV vẫn giữ tại bảng phân công và phần kết quả cá nhân. Thông tin v20.2.0, commit và kho Git được giữ trong phần 1.4; đặc điểm hệ thống có chủ đích chứa lỗ hổng được giữ trong phạm vi 1.1.
- Toàn bộ 50 tiêu đề mục đánh số và 13 mục đánh số trong mục lục có dấu chấm cuối số mục. Microsoft Word đã cập nhật mục lục, trường và số trang. Báo cáo hiện có 67 trang.
- Kiểm chứng sau lưu: 66 bảng giữ nguyên toàn bộ văn bản ô; 15 ảnh giữ nguyên dữ liệu nhúng; không còn các cụm nhãn tạm/bốn thành viên còn lại. Đã xuất đủ 67 ảnh trang riêng biệt, xem toàn bộ qua ảnh tổng quan và kiểm tra chi tiết các trang liên quan; đoạn môi trường thực nghiệm đã được giữ trọn trên một trang.
- SHA-256 báo cáo bàn giao: dec0867cd4246c9be41f862cf4f3a09ddcaeaee004f15782f0770cd76480225a. Bản trước sửa và dữ liệu QA ở C:\Users\anhnd\.codex\visualizations\2026\10\08\01a11925-fbdb-7cf2-85a1-7f218540e07a\report_revision_20261103; không đưa các tệp này vào bộ nộp.
- Thư mục nộp vẫn có 3 tài liệu chính và 1 thư mục minh chứng chưa nén như ghi chú 02/11/2026. Không sửa Excel hoặc minh chứng; không chạy lại các ca kiểm thử ứng dụng; không commit/push, không tạo agent, không dọn cache.
- Tiếp tục chỉnh trực tiếp bản báo cáo cuối; không chạy lại script dựng báo cáo cũ làm mất các chỉnh sửa đã duyệt.


## Trạng thái mới nhất: bộ nộp gọn, không có ZIP (02/11/2026)

- Người dùng yêu cầu chỉ giữ bản cuối để nộp; không để bản trùng hoặc ZIP, người dùng tự nén khi cần.
- Thư mục báo cáo - final hiện có đúng 3 tài liệu chính và 1 thư mục minh chứng chưa nén: Nhom13_BaoCaoNhom.docx; Nhom13_TestCaseTongHop.xlsx; Nhom13_ChecklistReview.xlsx; Nhom13_MinhChungKiemThu/.
- Đã đối chiếu mọi giá trị/công thức của hai Excel testcase: bản Nhom13_TestCaseTongHop_final.xlsx và bản cũ không có khác biệt dữ liệu. Giữ bản có định dạng final, đổi về tên chuẩn Nhom13_TestCaseTongHop.xlsx để khớp các tham chiếu đang dùng.
- Đã giải nén 54 file minh chứng; SHA-256 của từng file khớp dữ liệu trong ZIP. Không bỏ ảnh, dữ liệu, prompt hoặc kết quả chạy đã có trong gói minh chứng.
- Bản testcase cũ và ZIP được chuyển nguyên vẹn vào G:\Git_etc\pj\hk6\DamBaoChatLuongPhanMem\_work\luu_tru_ban_nop\20261102_161829. Đây là lưu trữ ngoài bộ nộp; không phải tài liệu cần nộp thêm.
- Báo cáo DOCX và checklist Excel giữ nguyên byte; bản testcase được giữ nguyên byte của bản final. Kiểm chứng bằng SHA-256 sau khi chuyển/đổi tên. Không sửa nội dung, không chạy lại test, không stage/commit/push, không dọn cache.
- Theo mục Sản phẩm nộp và trình bày trong đề bài: kết quả review chung (DOC hoặc Excel); kết quả kiểm thử cá nhân ghép một file (nên Excel); tài liệu minh chứng; mã nguồn hoặc link Git. ChecklistReview là review tài liệu/code; TestCaseTongHop là thiết kế và kết quả chạy testcase, dữ liệu và thực nghiệm AI. Giữ cả hai để dễ đối chiếu.
- Các ghi chép 4 file gồm ZIP, 5 file hoặc hậu tố DinhDang/final trong phần lịch sử phía dưới đã được thay thế bởi trạng thái này.


## Trạng thái mới nhất: bố cục checklist đã sửa (02/11/2026)

- Nguồn chính để sửa tiếp là `báo cáo - final/Nhom13_BaoCaoNhom.docx`. Không chạy lại các bộ dựng báo cáo cũ từ `Tôi_BaoCaoNhom.docx` vì sẽ mất định dạng và các cập nhật mới.
- Báo cáo hiện có 67 trang theo Word. Đã dựng đủ 67 ảnh trang khác nhau, rà ảnh tổng thể và ảnh chi tiết của 16 trang có checklist.
- 11 bảng, 124 dòng được chuyển sang 4 cột: ID checklist / Tiêu chí / Kết quả / Căn cứ. Giữ nguyên 91 Có, 18 Không, 15 N/A cùng toàn bộ ID và tiêu chí.
- Độ rộng các cột lần lượt 2,6 / 6,2 / 1,7 / 5,5 cm (tổng 16 cm). Bảng Times New Roman 12; trạng thái 13 đậm, tô nền nhẹ theo nhãn. Căn trái phần nội dung, không thụt đầu dòng trong ô; hàng tiêu đề lặp, chiều cao tự động, không cắt đôi dòng dữ liệu qua trang.
- Tham chiếu báo cáo được viết gọn theo mục, không lặp tên file dài từng dòng. Đường dẫn nguồn xuống dòng ở dấu gạch chéo, không bẻ rời đuôi tên file; đường dẫn và số dòng gốc được đối chiếu giữ nguyên.
- Bốn lời mở đầu cá nhân còn câu chờ cập nhật MSSV đã được điền theo mục: 2.2 K24DTCN115; 2.3 K24DTCN110; 2.4 K24DTCN113; 2.5 K24DTCN136. Mục 2.1 đã có thông tin; danh sách nhóm giữ nguyên thứ tự được chốt.
- 120 ID testcase, 15 ID unit, 20 ID yêu cầu giữ nguyên. Toàn bộ nội dung ô của các bảng ngoài checklist và tất cả ảnh nhúng được so trước/sau, không đổi. Đây là sửa trình bày, không chạy lại thí nghiệm hay thay kết quả.
- Word xuất PDF từng bị treo ở lượt cũ. Đã có cách kiểm tra thay thế hoạt động: Word Page.EnhMetaFileBits, Word phải hiển thị ở Print Layout, GoTo từng trang và chụp trang hiện tại. Không cần cài LibreOffice hay thêm PDF vào bộ nộp.
- Phương án nộp đã chốt trước đây gồm 4 file. Tại lần kiểm tra cuối thư mục có 5 file; ngoài bộ 4 có: Nhom13_TestCaseTongHop_DinhDang.xlsx. Bản bổ sung không do tác vụ sửa Word này tạo; giữ nguyên, chưa tự chọn/xóa bản Excel nào. Lượt này chỉ sửa DOCX trong bộ nộp; không ghi vào hai Excel và ZIP. Chưa commit/push; không dọn cache, không tạo agent.
- QA và bản trước sửa: `C:\Users\anhnd\.codex\visualizations\2026\10\08\01a11925-fbdb-7cf2-85a1-7f218540e07a\checklist_readability_20261102`. Audit: `final_layout_audit.json`; xem trước: `preview_checklist.png`; backup: `before.docx`. Các file này không nằm trong thư mục nộp.
- SHA-256 bản báo cáo tại lúc bàn giao: `28e50489f16e67b45cf4e93d4045a083a462b6691f21e266827d201f4030212d`. Kiểm tra lại file thực tế nếu người dùng tiếp tục chỉnh trong Word.

Thông tin về 55/65 trang hoặc QA PDF còn chờ ở các đoạn lịch sử phía dưới là trạng thái cũ, không phải trạng thái hiện tại.


Cập nhật: 02/11/2026. Đọc file này khi tiếp tục sau compact; kiểm tra trạng thái thực tế trước khi sửa. Đây là ghi chép công việc, không phải tài liệu nộp.

## Yêu cầu đã chốt với người dùng

- Môn: Đảm bảo chất lượng phần mềm. Đề tài: **Ứng dụng AI trong sinh dữ liệu kiểm thử**. Đối tượng: OWASP Juice Shop, https://github.com/juice-shop/juice-shop.
- Nhóm **13**, 5 thành viên. Họ tên và MSSV trong bảng dưới là thông tin người dùng xác nhận; dùng thống nhất trong bìa, bảng phân công, nội dung, Excel, slide và tên file.
- Thư mục cuối đặt trực tiếp tại **`G:\Git_etc\pj\hk6\DamBaoChatLuongPhanMem\báo cáo - final`**, không lồng trong thư mục `09_Nop_Bai`.
- Chỉ đặt các file nộp cuối trong thư mục cuối; tài liệu/số liệu sinh tự động, script, bản nháp và ảnh kiểm tra bố cục để ngoài đó. Giữ nguồn làm việc để đối chiếu.
- Người dùng tự commit. **Không stage, commit hay push.** Không tự dọn cache; không tạo subagent.
- Tên người dùng: Nguyễn Đức Anh, K24DTCN115. Người dùng muốn phụ trách phần có nhiều cơ hội thể hiện đóng góp; đã phân công CART và chủ trì thực nghiệm AI trong bộ cuối. Đây là phân công, không phải bảo đảm điểm số.

## Danh sách nhóm và ánh xạ công việc

| STT | Họ và tên | MSSV | Phần chuyên môn trong bộ cuối | Nhãn trong nguồn cũ |
| --- | --- | --- | --- | --- |
| 1 | Đoàn Nguyễn Đức Anh | K24DTCN114 | AUTH: đăng ký, xác thực | Nội dung AUTH trước đây thuộc `Tôi` |
| 2 | Nguyễn Đức Anh | K24DTCN115 | CART: giỏ hàng; chủ trì thực nghiệm AI, tổng hợp | Nội dung CART trước đây thuộc `Thành viên 2` |
| 3 | Nguyễn Thị Ngọc Anh | K24DTCN110 | PROD: tìm kiếm, đánh giá sản phẩm | `Thành viên 1` |
| 4 | Ngô Mai Anh | K24DTCN113 | PAY: địa chỉ, thanh toán | `Thành viên 3` |
| 5 | Trần Phương Linh | K24DTCN136 | FDB: phản hồi, CAPTCHA | `Thành viên 4` |

Phân biệt nhãn tạm trong chứng cứ lịch sử với danh sách STT mới. Không thay nhãn mù theo số thứ tự; ánh xạ theo module. Không đổi ID testcase hay kết quả để hợp tên mới.

## Tài liệu chi phối nội dung và định dạng

- Đề bài chính: `Yeu cau bai tap nhom - Kiem dinh TX (3.2026) v2.docx` tại gốc dự án. Theo hai phần: phần chung nhóm và phần chi tiết từng thành viên; có review đặc tả, review code, UI, unit, hộp đen và ứng dụng AI.
- Mẫu font, bìa, bố cục: `G:\Git_etc\pj\hk6\ChuyenDeCongNghePhanMem\bao-cao\Nguyễn Đức Anh K24DTCN115.docx`. Chỉ tham khảo định dạng, không lấy nội dung môn khác.
- Báo cáo nhóm đã được mở rộng ở lượt trước: Times New Roman 13, giãn dòng 1.3, lề trái 3 cm, các lề khác 2 cm; hai phần theo đề bài. Ảnh phải vừa khổ chữ, có chú thích, bố cục dễ đọc.
- Tài liệu tham khảo ưu tiên sách chuyên ngành; phiên bản báo cáo mở rộng có bốn tài liệu sách. Liên kết source và minh chứng được đặt ở phần thích hợp, không giả làm sách.
- Không đưa tên người dùng vào mọi chỗ hoặc trộn tên người khác từ mẫu. Bìa liệt kê nhóm đúng thứ tự đã chốt.

## Số liệu phải bảo toàn khi sửa tên và gom file

Theo kết quả đã lưu và báo cáo lượt trước (đối chiếu lại file dữ liệu khi cần):

- 120 testcase: 24/người; 16 API + 8 UI/người.
- 97 Pass, 23 Fail trên tập 120 case. 15 unit test Pass, mỗi phần 3 unit.
- 20 yêu cầu; 124 mục review; giữ nguyên ID và traceability.
- Đối chiếu AI: 60 mẫu AI và 60 mẫu rule-based; oracle khớp lần lượt 41/60 và 42/60. Không tuyên bố AI tốt hơn nếu số liệu không hỗ trợ.
- Dữ liệu AI xuất phát từ phiên làm việc đã lưu; không tự nhận đã gọi API LLM ngoài hoặc chạy lại thí nghiệm.
- Báo cáo nhóm mở rộng đã kiểm tra ở lượt trước: 65 trang, 65 bảng, 13 hình (10 ảnh UI thực, biểu đồ và sơ đồ). Kiểm tra lại sau sửa tên vì tên dài có thể đổi ngắt trang.
- Minh chứng kiểm thử mang ngày 08/10/2026. Ngày chỉnh tài liệu 02/11/2026 không phải ngày chạy lại test.

## Nguồn làm việc và file quan trọng

- Nguồn bộ nộp cũ: `KetQua_BaiTapNhom_AI_Testing\09_Nop_Bai\SQA_AI_Testing_Nhom5`.
- Bản lịch sử để đối chiếu, không chép đè bản cuối: `01_BaoCao\Tôi_BaoCaoNhom.docx` trong bộ nộp cũ. Đừng nhầm với bản nhóm ngắn ở thư mục khác.
- Các nhánh tương ứng: `01_BaoCao`, `02_TestCase`, `03_Review`, `04_DuLieu_AI`, `05_MinhChung`, `06_CaNhan`, `08_TrinhBay`.
- Script và QA lượt trước: `C:\Users\anhnd\.codex\visualizations\2026\10\08\01a11925-fbdb-7cf2-85a1-7f218540e07a\report_group13_20261102`.
- Các file ở thư mục QA: `build_report.py`, `common_sections.py`, `member_sections.py`, `input_inventory.json`, `scope_baseline.json`, `final_delivery_audit.json`, `expanded_group13.docx`, PDF và ảnh bố cục. Chúng là tài liệu làm việc, không phải bộ nộp cuối.

## Bộ cuối đã chốt lại theo yêu cầu mới nhất

- Người dùng yêu cầu không tạo/nộp PPTX và giảm số file. Chỉ giữ 4 file:
  1. `Nhom13_BaoCaoNhom.docx`: phần chung, đặc tả, kế hoạch và phần chi tiết cả 5 người.
  2. `Nhom13_TestCaseTongHop.xlsx`: toàn bộ testcase, unit và đối chiếu AI.
  3. `Nhom13_ChecklistReview.xlsx`: review tài liệu và source.
  4. `Nhom13_MinhChungKiemThu.zip`: dữ liệu AI và chứng cứ thực thi để đối chiếu.
- Không đặt DOCX cá nhân, SRS/kế hoạch riêng, PPTX hay file trung gian trong thư mục cuối. Nguồn cũ bên ngoài vẫn giữ.
- Giải nén ZIP ngay cạnh các tài liệu để có thư mục `Nhom13_MinhChungKiemThu`; đường dẫn chứng cứ trong Excel dùng thư mục đó.
- Sửa tham chiếu bên trong sang báo cáo nhóm và Excel tổng hợp; tránh tên file cũ hoặc tham chiếu tới các file riêng đã bỏ.

## Trạng thái tại thời điểm tạo checkpoint

- [x] Người dùng xác nhận đủ năm họ tên và MSSV, xác nhận thư mục cuối ở gốc dự án.
- [x] Tạo checkpoint này theo yêu cầu người dùng.
- [x] Tạo bộ cuối ở `báo cáo - final`, đồng bộ tên và phân công theo module.
- [x] Sửa tham chiếu tên file bên trong Word/Excel/slide.
- [x] Đối chiếu danh sách, ID testcase, unit, yêu cầu, kết quả và chứng cứ trước/sau.
- [x] Đã dựng 67 trang bằng Word và rà các bảng checklist; việc kiểm tra bố cục không còn bị chặn bởi xuất PDF.
- [x] Cập nhật checkpoint theo bộ 4 file. Người dùng review báo cáo tại thư mục cuối.

Khi tiếp tục: đọc trạng thái ở trên, xem file thực tế và chỉ làm phần chưa xong. Ghi rõ hạn chế nếu chưa render hoặc kiểm chứng được; không suy từ checkpoint rằng bộ cuối đã hoàn tất.

## Kết quả kiểm chứng cuối lượt làm việc

- Bộ cuối đúng 4 file ở gốc dự án; không có PPTX hay DOCX/Excel cá nhân.
- Bìa và tab cá nhân trong hai Excel theo đúng thứ tự 5 người. Không còn nhãn tạm trong 3 tài liệu cuối.
- So sánh theo ID: 120 testcase và kết quả từng case giữ nguyên; 97 Pass, 23 Fail. Có 15 ID unit, 20 ID yêu cầu. Các tập ID trước/sau được đối chiếu, không sửa kết quả thực thi.
- Hai workbook được mở, cập nhật và lưu bằng Excel; không có ô lỗi công thức trong XML đã lưu.
- ZIP chứa 53 file dữ liệu/chứng cứ được so byte với nguồn và giữ nguyên, thêm 1 file ánh xạ nhãn cũ sang tên thật.
- Báo cáo giữ 66 bảng theo XML (bao gồm bảng ngoài phần thân nếu có); nội dung 99.427 ký tự nguồn và 100.501 ký tự bản cuối theo bộ đếm văn bản XML. Chênh lệch do tên đầy đủ và ghi chú phân công.
- Word mở được báo cáo, trả về 55 trang ở lần tính hiện tại. Lượt cũ ghi 65 trang; không dùng số này để khẳng định bố cục cuối đã render.
- Hạn chế thực tế: render_docx.py thiếu LibreOffice; hai lần xuất PDF bằng Word bị treo. Đã đóng đúng các phiên Word ẩn do tác vụ này tạo; cần người dùng/agent sau mở Word để rà bố cục trực tiếp hoặc sửa bước xuất PDF. Chưa xác nhận QA ảnh toàn bộ trang cuối. Không cài thêm phần mềm chỉ để render.
- Các script và audit đặt ở thư mục QA ngoài dự án. Không commit, push, tạo agent hay dọn cache.
- Script kiểm chứng: verify_final.py; kết quả: final_content_audit.json tại thư mục QA đã ghi ở trên. Nếu chỉ review tên và số liệu thì đã xong; việc còn lại là bố cục/xuất xem trước.

- Kiểm tra cuối sau khi sửa xuống dòng Excel: 124 chuỗi ID trong checklist giữ nguyên; không còn ô lỗi công thức. Hai trang xem trước Excel đã xuất được bằng Excel và raster thành PNG. Đã sửa xuống dòng tên/MSSV thành LF để tránh ô vuông do CR.
- Tất cả file nguồn được so SHA-256 với đầu lượt và không đổi. Audit tổng hợp: final_group13_minimal_audit.json.
