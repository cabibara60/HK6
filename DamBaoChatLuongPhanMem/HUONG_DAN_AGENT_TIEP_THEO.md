# Bàn giao bài tập nhóm Đảm bảo chất lượng phần mềm

Ngày bàn giao: 07/10/2026 theo múi giờ Asia/Saigon. Người dùng yêu cầu tạm dừng để hôm sau tiếp tục, chỉ đưa hướng dẫn và tài liệu gốc lên GitHub; không commit các kết quả tự sinh.

## Mục tiêu và các yêu cầu phải giữ

Hoàn thiện bài tập nhóm theo đề bài có sẵn, chọn OWASP Juice Shop làm hệ thống được kiểm thử và chọn đề tài **Ứng dụng AI trong sinh dữ liệu kiểm thử**.

- Nhóm có 5 người. Dùng nhãn **Tôi**, **Thành viên 1**, **Thành viên 2**, **Thành viên 3**, **Thành viên 4** trong tên file và phân công; sau này người dùng đổi tên thật.
- Chia việc tương đối đều. Người dùng có thể làm nhiều hơn ở phần tích hợp, thí nghiệm AI và tổng hợp báo cáo.
- **Không chỉnh sửa bất kỳ tài liệu gốc nào.** Mọi sản phẩm mới nằm trong `KetQua_BaiTapNhom_AI_Testing/`.
- Kiểm tra kỹ font và dấu tiếng Việt của các sản phẩm mới. Dự kiến Word dùng Times New Roman, Excel dùng Arial; phải kiểm tra bản render thực tế trước khi giao.
- Request, kể cả payload API, phải dùng tên và nội dung có nghĩa. Ví dụ: tên `Nguyễn Minh An`, địa chỉ `25 đường Nguyễn Huệ, Quận 1`, phản hồi `Tôi muốn biết thời gian giao nước ép táo đến Quận 1.`. Các trường `ProductId`, `BasketId`, tên thuộc tính và endpoint phải giữ đúng source.
- Dữ liệu thử biên vẫn phải đúng số ký tự/kiểu dữ liệu cần kiểm tra. Có thể lặp một cụm có nghĩa để tạo chuỗi dài, thay vì chỉ dùng các chữ vô nghĩa.
- Bỏ qua toàn bộ thư mục kết quả khi dùng Git. Không đưa source Juice Shop tải về, ZIP phát hành, node_modules, runtime, dataset, log, ảnh, báo cáo tự sinh hoặc token fixture vào repository này.

## Tài liệu gốc cần đọc

Các đường dẫn dưới đây tương đối với thư mục chứa hướng dẫn này:

1. `Yeu cau bai tap nhom - Kiem dinh TX (3.2026) v2.docx`: đề bài chính, sản phẩm nộp và bố cục báo cáo.
2. `SQA Report 1.xlsx`: ví dụ báo cáo của một hệ thống thương mại điện tử khác; tham khảo cấu trúc, không sao chép nghiệp vụ hoặc kết quả của hệ thống đó.
3. `Dam bao chat luong phan mem - Dao Ngoc Phong v1.pptx`: tài liệu môn học, đã trích xuất khoảng 325 slide ở máy.
4. `Checklist (Review)/`: 15 checklist Excel cũ `.xls`. Đã đọc bằng Excel ở chế độ ReadOnly một số mẫu: SRS, kế hoạch test, test case, review code.
5. `Checklist (Review).rar`: bản nén gốc, giữ nguyên.

Đề bài yêu cầu nhóm chọn hệ thống có source và chạy được, đủ chức năng cho mỗi người; thực hiện review tài liệu theo checklist; từng người review đặc tả và code của chức năng mình chọn; tạo và thực thi test giao diện và hộp đen; có thể bổ sung kiểm thử đơn vị, tự động, AI. Kết quả review nhóm nộp thành một Word hoặc Excel. Kết quả kiểm thử cá nhân cần ghép thành một file, ưu tiên Excel. Báo cáo có trang bìa, phần chung nhóm và phần từng cá nhân. Chưa có thông tin xác nhận số nhóm, họ tên/MSSV và lịch nộp chính xác.

Đã tính SHA-256 của 19 file gốc và kiểm tra lại ở cuối phiên: **không có file gốc nào thay đổi**. Bảng hash nằm trong `_work/original_hashes.json` ở máy, không được đẩy Git.

## Source và môi trường được cố định

- Repository upstream: https://github.com/juice-shop/juice-shop
- Tag: `v20.2.0`.
- Commit: `5658473cf8814459bf89000ce373b20ed0b4eb37`.
- Source tải về ở `KetQua_BaiTapNhom_AI_Testing/source/juice-shop/`; Git checkout bị lỗi đường dẫn dài trên Windows lúc đầu, đã xử lý với `core.longpaths=true` và cố định lại tag release.
- Image Docker: `bkimminich/juice-shop:v20.2.0`.
- Digest: `sha256:8739101ade29358abb5469ee66ae78e582c97ed0a5543a4ad102e5fa5193526b`.
- Label revision của image: `5658473`, khớp commit nguồn.
- Container: `sqa-juice-shop-20-2`, đã tạo với mapping `127.0.0.1:3000:3000`.
- URL test: `http://127.0.0.1:3000`.
- Docker từng bị tắt; người dùng đã bật lại. Khi tiếp tục, kiểm tra container trước rồi dùng `docker start sqa-juice-shop-20-2` nếu cần. Không tự tạo container trùng tên.
- Có tải gói Windows dự phòng `juice-shop-20.2.0_node24_win32_x64.zip`, khoảng 126 MB, trong `_work/`. Không cần upload hoặc đưa vào Git LFS.
- Máy hiện có Node 24.19.0, font Times New Roman và Arial, Microsoft Word/Excel/PowerPoint. Playwright dùng Edge headless.
- Các challenge dùng LLM riêng trong Juice Shop báo chưa có dịch vụ tại `localhost:11434/v1`. Đề tài nhóm là **AI sinh dữ liệu kiểm thử**, không cần biến Juice Shop thành sản phẩm AI hoặc cài LLM chỉ để hoàn thành nhóm test chính.

Nếu agent ở máy khác chỉ có Git checkout, phải tải lại source đúng tag và chạy môi trường cục bộ. Kết quả ở máy hiện tại đã bị ignore nên không có trong clone mới.

## Phân công đã thiết kế

| Nhãn | Mã | Chuỗi nghiệp vụ | Test case dự kiến |
| --- | --- | --- | --- |
| Tôi | AUTH | Đăng ký, đăng nhập, đổi mật khẩu, đăng xuất; thêm tích hợp AI và báo cáo chung | 24 |
| Thành viên 1 | PROD | Tìm sản phẩm, xem chi tiết, đọc và viết đánh giá | 24 |
| Thành viên 2 | CART | Thêm giỏ, thay đổi số lượng, xóa hàng, kiểm tra tổng tiền và quyền sở hữu | 24 |
| Thành viên 3 | PAY | Tạo và chọn địa chỉ, quản lý thẻ thử, luồng chọn giao hàng và thanh toán | 24 |
| Thành viên 4 | FDB | CAPTCHA, phản hồi, mức đánh giá và giao diện hỗ trợ khách hàng | 24 |

Mã test: `TC-AUTH-001` đến `024` và tương tự cho bốn mảng còn lại. Có 20 mã yêu cầu bổ sung của nhóm, `REQ-{mã phân hệ}-01..04`. Các quy tắc SRS do nhóm đề xuất phải ghi rõ nguồn; không biến giả thuyết về bảo mật hay tính tiện dụng thành yêu cầu có sẵn của upstream.

## Công việc đã làm ở máy

Các thư mục sau **chỉ là trạng thái làm việc cục bộ, chưa phải bộ nộp hoàn chỉnh**:

- `_work/build_catalog.py`: tạo danh mục 120 test case, phân công, yêu cầu, 60 bộ dữ liệu AI và 20 bộ baseline theo quy tắc.
- `_work/catalog.json`: danh mục nền; status trong file này còn là `Not Run`. Khi làm Excel phải ghép theo ID với các file kết quả thực thi, không lấy status ở catalog làm kết quả cuối.
- `07_CongCu/run_api.py`: 74 ca API trên localhost. Đã đổi payload sang tên, địa chỉ, nội dung có nghĩa và chạy lại.
- `07_CongCu/run_unit.cjs`: 15 ca kiểm thử nhánh của handler gốc được biên dịch, có mock và SHA-256 của handler. Không phải coverage toàn dự án.
- `_work/run_ui.mjs`: 31 ca UI, có ảnh cho từng ID. Đã sửa một số lỗi harness như che token gây thay đổi response gốc, thiếu mock utils, chờ URL không khớp query và dữ liệu UI chưa tải lại khi chỉ đổi hash.
- `07_CongCu/run_ai_experiment.py`: chạy 60 bộ AI và 20 bộ baseline lên API. Baseline do trợ lý dựng từ quy tắc trong cùng phiên, **không phải thí nghiệm đo với người thật**.
- `04_DuLieu_AI/`: dataset và nhật ký prompt. Prompt là mô tả cách sinh trong phiên Codex; không khẳng định đã gọi một API AI ngoài hoặc một model độc lập.
- `05_MinhChung/`: log request/response, kết quả API/Unit/UI, ảnh UI, manifest source và thí nghiệm AI.
- `_work/runtime_fixture.json`: fixture có token còn dùng được ở máy. **Không commit, không đưa token vào tài liệu nộp.** Log API đã che token/mật khẩu thử.
- `_work/runtime/juice-shop_20.2.0/build/routes/`: handler lấy từ container đúng phiên bản để chạy unit mock.
- `_work/node_modules`: junction tới dependency runtime của Codex; không sao chép hay commit.

Các thư mục `01_BaoCao`, `02_TestCase`, `03_Review`, `06_CaNhan` đã tạo nhưng **chưa có bộ Word/Excel nộp hoàn thiện**. Chưa tạo slide nhóm.

## Kết quả sơ bộ và giới hạn cần giữ

Snapshot mới nhất đọc trước khi tạm dừng:

- API: 74 ca, 56 Pass, 18 Fail.
- Unit có mock: 15 ca, 15 Pass.
- UI: 31 ca, 29 Pass, 2 Fail theo snapshot cuối. Hai ca `TC-PAY-019` và `TC-PAY-020` cần kiểm tra lại harness trước khi lập defect: ca xóa có thể assert số hàng quá sớm; ca quay lại checkout có thể chưa chờ navigation hoặc không dùng đúng nút quay lại của ứng dụng. Không coi hai ca đó là lỗi sản phẩm đã xác minh.
- Thí nghiệm dữ liệu: baseline 20 bản ghi, 4 loại tình huống, 16 Accepted / 2 Rejected / 2 Server Error. AI 60 bản ghi, 12 loại tình huống, 40 Accepted / 13 Rejected / 7 Server Error. Accepted chỉ nghĩa là API nhận request, **không đồng nghĩa dữ liệu đúng**. Hai tập khác kích thước và do cùng trợ lý tạo, không được kết luận AI tăng hiệu quả hay tiết kiệm thời gian từ các số này.

Juice Shop cố ý chứa lỗ hổng. Ví dụ đã quan sát API nhận số lượng âm/lẻ/0, đọc giỏ người khác, mạo danh tác giả review, trả đáp án CAPTCHA, nhận rating ngoài 1..5 và lỗi 500 ở một số đầu vào. Phân biệt:

1. Hành vi theo code hiện tại.
2. Tiêu chí an toàn hoặc chất lượng nhóm đề xuất trong SRS bổ sung.
3. Lỗi cố ý của ứng dụng đào tạo.
4. Lỗi thật của runner hoặc fixture.

Không tự sửa source để làm các ca Pass. Không nâng kết quả sơ bộ thành kết quả cuối nếu chưa đối chiếu lại log và oracle. Một số validator UI khác server; đặc biệt biên mật khẩu 5..40 là từ form đăng ký, năm thẻ 2080..2099 là quy tắc model của ứng dụng thử nghiệm.

## Việc cần làm tiếp khi người dùng yêu cầu tiếp tục

1. Đọc lại đề bài gốc và checklist cần dùng; giữ nguyên 19 file gốc.
2. Kiểm tra Docker/container; đọc log và dataset hiện có ở máy trước khi chạy lại. Không rerun toàn bộ nếu chỉ cần xác minh vài ca chưa rõ.
3. Xác minh hai ca UI PAY nêu trên. Ghi rõ thao tác, status/body, ảnh và tiêu chí nếu lập defect.
4. Rà soát chất lượng danh mục: cụ thể hóa endpoint, precondition, thao tác và kết quả mong đợi cho từng ca. Dùng payload có nghĩa, trích ID thật từ fixture, phân biệt kỳ vọng theo code với tiêu chí nhóm đề xuất.
5. Viết SRS bổ sung cho phạm vi 5 chuỗi nghiệp vụ; ghi mã yêu cầu, nguồn, biên, quyền truy cập và ngoại lệ. Review SRS, kế hoạch test, test case và code theo các checklist gốc, có bằng chứng file/dòng và kết luận Có/Không/N/A; đừng tự ghi mọi dòng đều đạt.
6. Tạo Excel tổng hợp của 5 người, có sheet từng người, test case, kết quả thực tế, defect, traceability và phần AI. Tạo hồ sơ cá nhân với nhãn dễ đổi tên. Ghép kết quả thực thi theo test ID, không ghi Pass cho ca chưa chạy.
7. Viết báo cáo Word theo bố cục đề bài: bìa còn placeholder nhóm/tên/MSSV, phần chung và phần từng người. Nêu thí nghiệm AI và giới hạn; không dựng số liệu thời gian hoặc tỉ lệ cải thiện.
8. Dùng skills documents/spreadsheets phù hợp, dependency runtime của Codex. Spreadsheet skill yêu cầu `@oai/artifact-tool`; builder draft `_work/probe.mjs` đã đọc các API định dạng cơ bản. Chưa chạy marker authoring workbook vì chưa tạo workbook mới.
9. Render và kiểm tra mọi trang/worksheet cần giao, kiểm tra Times New Roman/Arial, dấu tiếng Việt, bảng bị cắt, dòng bị che. Renderer DOCX có sẵn trong skill; môi trường này chưa thấy bundled LibreOffice nên cần kiểm tra đường render phù hợp, có thể dùng Word cài sẵn để xuất PDF nếu được phép và kiểm tra ảnh. Không khẳng định đã kiểm tra font của sản phẩm chưa tạo.
10. Kiểm tra lại hash tài liệu gốc; giữ toàn bộ sản phẩm mới trong thư mục kết quả đã ignore. Báo rõ phần hoàn tất và phần còn thiếu cho người dùng.

## Tình trạng Git và cách tiếp tục push

Repository gốc của cả môn học: `HK6`, nhánh `main`, remote `https://github.com/nonamcabibaranani-design/HK6.git`.

Trước khi bàn giao, hai commit chưa push đã vô tình đưa 67 file tự sinh, trong đó có ZIP trên 100 MB, vào lịch sử. `.gitignore` không tự xóa blob trong commit cũ. Cần dựng lại phần lịch sử **chưa công bố** từ `origin/main` với tree giữ tài liệu gốc, hướng dẫn này và các thay đổi khác của người dùng, nhưng loại toàn bộ `DamBaoChatLuongPhanMem/KetQua_BaiTapNhom_AI_Testing/`. Nhánh sao lưu chỉ giữ cục bộ, tuyệt đối không `git push --all` hoặc `--mirror` vì có thể đẩy lại blob lớn.

Lần kiểm tra remote trong phiên này GitHub trả **HTTP 403, `Your account is suspended`**. Đây là trở ngại riêng với lỗi file lớn. Không đoán push đã thành công. Khi tài khoản được khôi phục hoặc người dùng đưa remote khác có quyền ghi, fetch và xác minh remote chưa tiến thêm trước khi push. Không force push vào lịch sử đã có trên remote.

Chỉ coi upload hoàn tất khi `git push` thành công và có kiểm tra SHA của `refs/heads/main` trên remote khớp commit cục bộ. Cập nhật các dòng trạng thái Git trong hướng dẫn này theo kết quả thật nếu làm tiếp ở máy khác.
