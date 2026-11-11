from pathlib import Path
from io import BytesIO
import hashlib, json, sys
from docx import Document
from docx.shared import Cm, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from figures import create

sys.stdout.reconfigure(encoding='utf-8')
W=Path(__file__).resolve().parent; ROOT=W.parents[1]
DEST=ROOT/'2026-11-10'; DEST.mkdir(exist_ok=True)
OUT=DEST/'N02 Nguyễn Đức Anh.docx'
SYS=ROOT/'N02 Nguyễn Đức Anh - K24DTCN115.docx'; QA=ROOT/'N02 Nguyễn Đức Anh.docx'
old=Document(SYS); prior=Document(QA); d=Document(QA)
sha=lambda f:hashlib.sha256(f.read_bytes()).hexdigest()
inputs={path.name:sha(path) for path in [SYS,QA]}
for e in list(d._element.body):
    if e.tag!=qn('w:sectPr'):d._element.body.remove(e)
create()
def run(p,s,bold=False):
    r=p.add_run(s);r.font.name='Times New Roman';r.font.size=Pt(13);r.font.bold=bold
    r.font.color.rgb=RGBColor(0,0,0)
    r._element.get_or_add_rPr().rFonts.set(qn('w:eastAsia'),'Times New Roman')
    return r
def fmt(p,after=0):
    f=p.paragraph_format;f.line_spacing=1.5;f.space_before=Pt(0);f.space_after=Pt(after)
    f.widow_control=True
def para(s,bold=False,center=False):
    p=d.add_paragraph();fmt(p);p.alignment=WD_ALIGN_PARAGRAPH.CENTER if center else WD_ALIGN_PARAGRAPH.LEFT
    run(p,s,bold);return p
def head(s,page=False,level=2):
    p=d.add_paragraph(style='Heading '+str(level));fmt(p,3);p.paragraph_format.space_before=Pt(4)
    p.paragraph_format.keep_with_next=True;p.paragraph_format.page_break_before=page
    run(p,s,True);return p
def tbl(headers,rows,widths):
    t=d.add_table(rows=1,cols=len(headers));t.style='Table Grid';t.autofit=False
    for c,w in zip(t.columns,widths):c.width=Cm(w)
    for n,row in enumerate([headers]+list(rows)):
        tr=t.rows[0] if n==0 else t.add_row();pr=tr._tr.get_or_add_trPr();pr.append(OxmlElement('w:cantSplit'))
        if not n:pr.append(OxmlElement('w:tblHeader'))
        for cell,txt,w in zip(tr.cells,row,widths):
            cell.width=Cm(w);p=cell.paragraphs[0];fmt(p);p.alignment=WD_ALIGN_PARAGRAPH.LEFT;run(p,txt,not n)
            if not n:
                shade=OxmlElement('w:shd');shade.set(qn('w:fill'),'EEEEEE');cell._tc.get_or_add_tcPr().append(shade)
    return t
fig_count=0
def pic(data,caption,width=15.6):
    global fig_count
    fig_count+=1;p=d.add_paragraph();p.alignment=WD_ALIGN_PARAGRAPH.CENTER;fmt(p)
    p.paragraph_format.line_spacing=1;p.paragraph_format.keep_with_next=True
    p.add_run().add_picture(data,width=Cm(width))
    cp=para(f'Hình {fig_count}. {caption}',center=True);cp.paragraph_format.space_after=Pt(4)
def orig(index,title,width=15.6):
    el=old._element.body[index];rid=next(el.iter(qn('a:blip'))).get(qn('r:embed'))
    pic(BytesIO(old.part.related_parts[rid].blob),title,width)
def custom(name,title,width=15.6):pic(str(W/(name+'.png')),title,width)
def qtable(index,w):
    rows=[[c.text for c in row.cells] for row in prior.tables[index].rows];return tbl(rows[0],rows[1:],w)
def sql(s):
    p=para(s);p.paragraph_format.left_indent=Cm(.35)
    return p

para('KIỂM TRA BÀI 04: ĐẢM BẢO CHẤT LƯỢNG PHẦN MỀM',True,True)
para('Mã SV: K24DTCN115');para('Họ tên: Nguyễn Đức Anh');para('Tên đề tài: TRANG WEB XEM PHIM')
head('PHẦN 1. XÂY DỰNG TRANG WEB',level=1)
para('Hai chức năng của hệ thống: (1) Tìm kiếm phim; (2) Xem phim.')
head('1. Giới thiệu đề tài và biểu đồ use case hệ thống')
para('Website giúp người dùng tìm một phim trong danh mục và xem phim trên trình duyệt. Người dùng có thể tìm theo một phần tên phim, chọn thể loại, năm phát hành, rồi mở trình phát từ kết quả. Dữ liệu mẫu gồm 8 phim khả dụng và 1 phim chưa phát hành; các phim dùng chung một video minh họa 30 giây.')
orig(28,'Use case tổng quát của trang web xem phim')
tbl(['Tác nhân','Use case','Kết quả'],[
('Người dùng','UC01 – Tìm kiếm phim','Nhận danh sách phim phù hợp hoặc thông báo không có kết quả.'),
('Người dùng','UC02 – Xem phim','Mở phiên xem của phim đã chọn, phát video và cập nhật trạng thái.')],[3.15,4.9,7.87])
para('Giao diện viết bằng React/TypeScript; Spring Boot xử lý yêu cầu và PostgreSQL lưu danh mục phim, thể loại, phiên xem.')

head('2. Phân tích hệ thống',True,1)
head('2.1. Biểu đồ use case chi tiết cho hai chức năng')
custom('uc-search','Use case chi tiết UC01 – Tìm kiếm phim',14.5)
custom('uc-watch','Use case chi tiết UC02 – Xem phim',14.5)
head('2.2. Kịch bản cho hai chức năng')
tbl(['Nội dung','UC01 – Tìm kiếm phim','UC02 – Xem phim'],[
('Tiền điều kiện','Danh mục phim đã có dữ liệu.','Người dùng chọn một phim khả dụng.'),
('Luồng chính','1. Nhập tên, chọn thể loại/năm. 2. Gửi tìm kiếm. 3. Hệ thống lọc phim và hiển thị kết quả.','1. Nhấn Xem phim. 2. Hệ thống tạo phiên, trả nguồn video. 3. Người dùng phát, tạm dừng hoặc tua; hệ thống lưu tiến độ.'),
('Ngoại lệ','Không có phim: báo danh sách rỗng. Lỗi tải: cho phép Thử lại.','Phim ẩn/không tồn tại: từ chối mở. Nguồn phát lỗi: báo lỗi và kết thúc phiên.'),
('Hậu điều kiện','Giữ điều kiện khi chuyển trang; xóa lọc để xem lại danh mục.','Phiên lưu vị trí và trạng thái; xem lại sau khi kết thúc sẽ mở phiên mới.')],[2.65,6.55,6.72])

head('2.3. Biểu đồ hành động cho hai chức năng',True)
para('UC01 – Tìm kiếm phim. Khi mở trang, hệ thống tải danh mục khả dụng. Khi người dùng gửi điều kiện mới, hệ thống quay về trang đầu, kiểm tra dữ liệu rồi tìm các phim thỏa đồng thời các điều kiện đã nhập.')
orig(57,'Biểu đồ hành động UC01 – Tìm kiếm phim')
para('Ví dụ: tìm “bình minh”, chọn Phiêu lưu và năm 2026 cho một kết quả là Chạm đến bình minh. Nếu đổi sang từ khóa không khớp, hệ thống hiển thị danh sách rỗng. Nếu yêu cầu bị lỗi, người dùng có thể giữ bộ lọc và nhấn Thử lại.')
head('2.3. Biểu đồ hành động – Xem phim (tiếp)',True)
para('UC02 – Xem phim. Người dùng chọn một kết quả; hệ thống kiểm tra phim có thể phát, tạo phiên và trả nguồn video. Trình phát gửi sự kiện phát, tạm dừng, tua, kết thúc hoặc lỗi nguồn.')
orig(60,'Biểu đồ hành động UC02 – Xem phim')
para('Vị trí phát phải nằm từ 0 đến thời lượng phim. Khi hết video, phiên chuyển sang ENDED; khi lỗi nguồn, phiên chuyển sang FAILED. Người dùng mở phiên mới nếu muốn xem lại.')

head('2.4. Biểu đồ trình tự mức phân tích cho hai chức năng',True)
custom('seq-search','Trình tự phân tích UC01 – tìm kiếm có chọn thể loại',15.5)
custom('seq-watch','Trình tự phân tích UC02 – mở và điều khiển phiên xem',15.5)
para('Hai sơ đồ mô tả luồng chính giữa tác nhân, lớp biên, lớp điều khiển và lớp thực thể. Mũi tên nét đứt là phản hồi.')

head('2.5. Biểu đồ lớp thực thể cho hai chức năng',True)
custom('entity','Lớp thực thể dùng chung của UC01 và UC02')
para('UC01 đọc Movie và Genre; UC02 đọc Movie và tạo hoặc cập nhật PlaybackSession. Một đối tượng Movie có thể xuất hiện trong nhiều lần tìm kiếm và có nhiều phiên xem độc lập.')
head('3. Thiết kế cơ sở dữ liệu',level=1)
head('3.1. Đặc điểm các thực thể và mối quan hệ')
tbl(['Thực thể','Đặc điểm và quan hệ'],[
('Movie (Phim)','Có tên, năm, nguồn phát, thời lượng và trạng thái khả dụng. Một phim thuộc 0..n thể loại.'),
('Genre (Thể loại)','Tên thể loại duy nhất. Một thể loại có 0..n phim; quan hệ nhiều–nhiều với Movie được triển khai bằng bảng movie_genre.'),
('PlaybackSession (Phiên xem)','Mỗi phiên thuộc đúng một phim; một phim có 0..n phiên. Phiên lưu vị trí, trạng thái và thời điểm bắt đầu/kết thúc.')],[5.05,10.87])

head('3.2. Thiết kế cơ sở dữ liệu',True)
tbl(['Bảng','Khóa và thuộc tính chính'],[
('movies','PK movie_id (bigint); title, synopsis, release_year, duration_seconds, poster_url, media_url, status. Năm 1000–9999; thời lượng > 0; status: AVAILABLE hoặc UNAVAILABLE.'),
('genres','PK genre_id (bigint); name duy nhất, description, status (ACTIVE hoặc INACTIVE).'),
('movie_genre','PK ghép (movie_id, genre_id); hai cột đồng thời là FK đến movies và genres. Một cặp phim–thể loại chỉ xuất hiện một lần.'),
('playback_sessions','PK session_id (UUID); FK movie_id; owner_key_hash, position_seconds, status, started_at, ended_at, last_event_seq, version. Vị trí và số thứ tự sự kiện không âm.')],[4.2,11.72])
head('3.3. Một số câu lệnh truy vấn')
para('UC01 – Tìm “bình minh”, thể loại Phiêu lưu, năm 2026.',True)
sql("SELECT m.movie_id, m.title FROM movies m\nJOIN movie_genre mg ON mg.movie_id = m.movie_id\nJOIN genres g ON g.genre_id = mg.genre_id\nWHERE m.status = 'AVAILABLE' AND g.status = 'ACTIVE'\n  AND g.genre_id = 1 AND m.release_year = 2026\n  AND LOWER(m.title) LIKE '%bình minh%'\nORDER BY m.release_year DESC, m.movie_id DESC LIMIT 6 OFFSET 0;")
para('UC02 – Lấy nguồn phát và thời lượng phim mã 1.',True)
sql("SELECT movie_id, media_url, duration_seconds FROM movies\nWHERE movie_id = 1 AND status = 'AVAILABLE';")
para('UC02 – Đọc tiến độ theo mã phiên (:sid) và mã băm khóa (:hash).',True)
sql('SELECT status, position_seconds FROM playback_sessions\nWHERE session_id = :sid AND owner_key_hash = :hash;')

head('3.4. Thiết kế giao diện cho hai chức năng',True)
para('UC01 – Tìm kiếm phim. Nhập từ khóa trong ô tìm kiếm trên thanh đầu trang. Chọn thể loại/năm rồi áp dụng bộ lọc. Khi có nhiều trang, nút Trước/Sau giữ nguyên điều kiện.')
custom('ui-search','Thiết kế màn hình tìm kiếm với một phim phù hợp')
para('Khi không có phim, màn hình hiển thị thông báo rỗng và cho phép xóa bộ lọc. Khi tải lỗi, nút Thử lại gửi lại cùng yêu cầu.')
para('UC02 – Xem phim. Từ kết quả, nhấn Xem phim để mở trang có tên phim, trình phát, thanh tiến độ và trạng thái phiên.')
custom('ui-watch','Thiết kế màn hình đang phát video minh họa')
para('Người dùng phát, tạm dừng hoặc tua bằng điều khiển video. Khi kết thúc có thể chọn Xem lại; nút Quay lại đưa người dùng về danh sách phim.')

head('4. Biểu đồ thành phần cho hệ thống',True,1)
custom('components','Các thành phần phần mềm và chiều gọi',15.7)
para('Giao diện gọi API danh mục để lấy thể loại, tìm phim; gọi API phiên xem để mở phiên và ghi trạng thái. Hai nhóm API nằm trong cùng backend. Trình phát tải tệp MP4 từ máy chủ web.')
head('5. Biểu đồ triển khai cho hệ thống',level=1)
custom('deploy','Các nút triển khai của bản demo',15.7)
para('Trình duyệt truy cập localhost:8088. Nginx trong dịch vụ web phục vụ giao diện và /media, chuyển /api đến backend:8080. Backend kết nối db:5432; PostgreSQL lưu dữ liệu trên volume movie-data.')

head('PHẦN 2. KIỂM THỬ CHỨC NĂNG',True,1)
para('Chức năng thực hiện: Tìm kiếm phim (UC01).',True)
para('Mặc định page = 0, size = 6, không lọc thể loại/năm. Mỗi ca dùng cùng bộ dữ liệu mẫu. Các kết quả dưới đây là kết quả mong đợi khi chạy kiểm thử.')
head('Câu 1. Lập sơ đồ chuyển trạng thái')
rid=prior.inline_shapes[0]._inline.graphic.graphicData.pic.blipFill.blip.embed
pic(BytesIO(prior.part.related_parts[rid].blob),'Trạng thái của chức năng Tìm kiếm phim')
qtable(3,[2.8,4.6,8.52])
para('Ví dụ: ở S4, xóa lọc (e11) và Thử lại (e12) cùng đưa hệ thống về S1. Chỉ e12 giữ điều kiện tìm kiếm và số trang đã chọn.')

head('Câu 2. Dùng kỹ thuật bảng quyết định để xác định test cases',True)
para('D1: từ khóa rỗng hoặc dài không quá 200 ký tự. D2: nếu nhập, thể loại phải tồn tại và ACTIVE, năm từ 1000 đến 9999; trang ≥ 0, cỡ trang 1–50. D3: xử lý yêu cầu thành công. D4: trang kết quả có ít nhất một phim.')
para('Đ = đúng; S = sai; “–” = không cần xét; X = hành động được chọn.')
qtable(4,[7.42,1.7,1.7,1.7,1.7,1.7])
head('Test case cho từng quy tắc')
tbl(['Mã / quy tắc','Dữ liệu hoặc thao tác','Kết quả mong đợi'],[
('QD01 / R1','Từ khóa gồm 201 ký tự a.','HTTP 400: từ khóa quá dài.'),
('QD02 / R2','Từ khóa “bình minh”; year = 999.','HTTP 400: năm không hợp lệ.'),
('QD03 / R3','Đầu vào hợp lệ; mô phỏng API trả 503.','Báo lỗi tải; có Thử lại.'),
('QD04 / R4','Tìm “zzzzkhongcophim”.','HTTP 200; danh sách rỗng.'),
('QD05 / R5','“bình minh”, genreId = 1, year = 2026.','HTTP 200; đúng một phim: Chạm đến bình minh.')],[2.7,6.35,6.87])

head('Câu 3. Dùng kỹ thuật lớp tương đương để xác định test cases',True)
para('Chia đầu vào thành các lớp có cùng cách xử lý, chọn một giá trị đại diện cho mỗi lớp. Trong từng ca chỉ thay điều kiện ghi trong bảng; các tham số còn lại dùng giá trị mặc định. Mỗi giá trị ngăn bởi dấu chấm phẩy được gửi ở một lần thử riêng.')
tbl(['Mã','Lớp và giá trị đại diện','Kết quả mong đợi'],[
('TD01','Không lọc tên: bỏ trống; chỉ nhập khoảng trắng.','200; tổng 8 phim khả dụng, trang đầu 6 phim.'),
('TD02','Tên hợp lệ và khớp: “  BÌNH   MINH  ”.','200; chuẩn hóa thành “bình minh”, trả phim mã 1.'),
('TD03','Tên hợp lệ nhưng không có kết quả: “zzzzkhongcophim”; tên phim ẩn “Phim chưa phát hành”.','200; không có phim trong cả hai lần tìm.'),
('TD04','Tên quá dài: 220 ký tự a.','400; từ chối đầu vào.'),
('TD05','Thể loại hợp lệ: genreId = 1 (Phiêu lưu).','200; có 4 phim, mã 1, 4, 7, 8; không có phim ẩn mã 9.'),
('TD06','Thể loại sai miền, đã ẩn, không tồn tại: 0; 4; 999999.','400 ở mỗi lần gửi.'),
('TD07','Năm hợp lệ: 2026. Năm ngoài miền: 998; 10001.','2026: 200, chỉ phim năm 2026. Hai năm ngoài miền: 400.'),
('TD08','Trang có dữ liệu: page = 1; trang sau kết quả cuối: 2; trang âm: −3.','Lần lượt: 200 và 2 phim; 200, rỗng nhưng tổng vẫn là 8; 400.'),
('TD09','Cỡ trang hợp lệ: size = 4. Cỡ trang sai: −2; 60.','size = 4: 200, có 4/8 phim ở trang đầu. Hai ca sai: 400.')],[1.65,7.25,7.02])
para('Các lớp không lọc thể loại/năm và cỡ trang mặc định đã có trong TD01. Các giá trị bị giao diện chặn được gửi trực tiếp đến GET /api/movies để kiểm tra phía máy chủ.')

head('Câu 4. Dùng kỹ thuật giá trị biên để xác định test cases',True)
para('Kiểm tra tại biên, ngay trong biên và ngay ngoài biên. Mỗi giá trị sau là một lần gửi độc lập; chỉ thay trường đang xét. Chuỗi dùng ký tự z để không vô tình khớp tên phim mẫu.')
tbl(['Mã / trường','Giá trị thử','Kết quả mong đợi'],[
('B01 – Độ dài từ khóa','0; 1 ký tự.','0: hợp lệ, trang đầu có 6/8 phim. 1 ký tự z: hợp lệ, 0 phim.'),
('B02 – Độ dài tối đa 200','199; 200; 201 ký tự z.','199 và 200: HTTP 200, 0 phim. 201: HTTP 400.'),
('B03 – Năm tối thiểu 1000','999; 1000; 1001.','999: 400. 1000 và 1001: 200, không có phim mẫu.'),
('B04 – Năm tối đa 9999','9998; 9999; 10000.','9998 và 9999: 200, rỗng. 10000: 400.'),
('B05 – Trang đầu và cuối','page = −1; 0; 1; 2, với size = 6.','−1: 400. Các trang 0, 1, 2: 200, lần lượt 6, 2, 0 phim; tổng vẫn là 8.'),
('B06 – Cỡ trang tối thiểu 1','size = 0; 1; 2.','0: 400. 1 và 2: 200, lần lượt có 1 và 2 phim trên trang đầu.'),
('B07 – Cỡ trang tối đa 50','size = 49; 50; 51.','49 và 50: 200, có đủ 8 phim. 51: 400.'),
('B08 – Mã thể loại tối thiểu 1','genreId = 0; 1; 2.','0: 400. 1 và 2 là thể loại ACTIVE: 200; chỉ trả phim thuộc thể loại tương ứng.')],[3.6,4.3,8.02])
para('Số trang bắt đầu từ 0. Trang vượt số trang có dữ liệu vẫn là một yêu cầu hợp lệ; cần phân biệt danh sách rỗng với lỗi tham số.')

head('Câu 5. Dùng kỹ thuật đường thi hành cơ bản để xác định test cases',True)
para('Xét một lần xử lý tìm kiếm từ nhận yêu cầu đến trả kết quả. Các kiểm tra chi tiết của từng trường được gộp thành nút 2; vòng lặp hiển thị thẻ phim và xử lý nội bộ của CSDL nằm ngoài đồ thị này.')
custom('cfg','Đồ thị luồng điều khiển của một lần tìm kiếm')
tbl(['Nút','Ý nghĩa và nhánh đi'],[
('1–3','1: nhận yêu cầu. 2: đầu vào hợp lệ? Sai → 3 (trả 400); đúng → 4.'),
('4–5','4: có từ khóa sau chuẩn hóa? Có → 5 (thêm điều kiện tên); không → 6. Sau 5 → 6.'),
('6–7','6: có chọn thể loại? Có → 7 (thêm lọc thể loại); không → 8. Sau 7 → 8.'),
('8–9','8: có năm? Có → 9 (thêm lọc năm); không → 10. Sau 9 → 10.'),
('10–11','10: truy vấn thành công? Sai → 11 (báo lỗi); đúng → 12. Truy vấn luôn lọc AVAILABLE.'),
('12–15','12: trang có phim? Có → 14 (trả danh sách); không → 13 (trả rỗng). Các nút 3, 11, 13, 14 đều đi đến nút 15 (kết thúc).')],[2.8,13.12])
para('Đồ thị liên thông có N = 15 nút, E = 20 cạnh. Độ phức tạp chu trình V(G) = E − N + 2 = 7; cũng bằng 6 nút quyết định + 1. Cần 7 đường độc lập cho mô hình này.',True)

head('Câu 5 (tiếp). Bảy đường thi hành độc lập và test case',True)
para('Điều kiện chung: dữ liệu mẫu không đổi, page = 0, size = 6. Ngoài tham số nêu trong bảng, bộ lọc được bỏ trống. Chỉ TC-CS6 chủ động gây lỗi dịch vụ.')
paths=[
 [1,2,4,6,8,10,12,14,15],[1,2,3,15],[1,2,4,5,6,8,10,12,14,15],
 [1,2,4,6,7,8,10,12,14,15],[1,2,4,6,8,9,10,12,14,15],
 [1,2,4,6,8,10,11,15],[1,2,4,5,6,8,10,12,13,15]]
cases=[
 ('Không nhập điều kiện.','200; trang đầu 6/8 phim.'),
 ('Gửi year = 999.','400; không trả danh sách.'),
 ('Chỉ nhập “bình minh”.','200; đúng phim mã 1.'),
 ('Chỉ chọn genreId = 1.','200; 4 phim Phiêu lưu: 1, 4, 7, 8.'),
 ('Chỉ nhập year = 2026.','200; có các phim mã 8, 4, 1 theo thứ tự.'),
 ('Không lọc; mô phỏng dịch vụ tìm kiếm lỗi 503.','Hiển thị lỗi, cho phép Thử lại.'),
 ('Chỉ nhập “zzzzkhongcophim”.','200; trang rỗng, tổng 0 phim.') ]
tbl(['Mã','Đường thi hành theo số nút','Dữ liệu → kết quả mong đợi'],[
 ('TC-CS'+str(i),' → '.join(map(str,path)),data+' → '+expect)
 for i,(path,(data,expect)) in enumerate(zip(paths,cases),1)],[2.25,6.05,7.62])
para('TC-CS1 là đường cơ sở. Sáu đường tiếp theo lần lượt thêm cạnh 2→3, 4→5, 6→7, 8→9, 10→11 và 12→13 chưa xuất hiện ở các đường trước. Bảy đường hợp lại phủ đủ 20 cạnh. Đây là độ phủ của thiết kế test case, chưa phải kết quả chạy thử website.')

d.core_properties.title='Kiểm tra Bài 04 – Đảm bảo chất lượng phần mềm'
d.core_properties.author='Nguyễn Đức Anh';d.core_properties.subject='Trang web xem phim – Tìm kiếm phim và Xem phim'
d.save(OUT)
assert all(sha(ROOT/n)==h for n,h in inputs.items())
guard={'sources':inputs,'out':str(OUT),'figures':fig_count,'paths':paths}
(W/'manifest.json').write_text(json.dumps(guard,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps({'output':str(OUT),'figures':fig_count,'tables':len(d.tables),'paragraphs':len(d.paragraphs)},ensure_ascii=False))
