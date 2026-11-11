from pathlib import Path
from collections import Counter
from copy import deepcopy
import hashlib, json, shutil, sys, zipfile
from docx import Document
from docx.shared import Cm, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from PIL import Image, ImageDraw, ImageFont

sys.stdout.reconfigure(encoding='utf-8')
ROOT = Path(__file__).resolve().parents[2]
WORK = Path(__file__).resolve().parent
SOURCE = ROOT / 'N02 Nguyễn Đức Anh - K24DTCN115.docx'
OUT = ROOT / 'Nguyễn Đức Anh - K24DTCN115 - Đảm bảo chất lượng phần mềm - Tìm kiếm phim.docx'
REF = WORK / 'reference.docx'
shutil.copy2(SOURCE, REF)
source_hash = hashlib.sha256(SOURCE.read_bytes()).hexdigest()
doc = Document(REF)
for element in list(doc._element.body):
    if element.tag != qn('w:sectPr'):
        doc._element.body.remove(element)

def para(text='', bold=False, center=False, style=None, after=0):
    p = doc.add_paragraph(style=style)
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(after)
    p.paragraph_format.widow_control = True
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER if center else WD_ALIGN_PARAGRAPH.JUSTIFY
    r = p.add_run(text); r.bold = bold; r.font.name = 'Times New Roman'; r.font.size = Pt(13)
    r._element.get_or_add_rPr().rFonts.set(qn('w:eastAsia'), 'Times New Roman')
    return p

def heading(text, page=False):
    p = para(text, True, style='Heading 1', after=4)
    p.paragraph_format.keep_with_next = True
    p.paragraph_format.page_break_before = page
    return p

def sub(text):
    p = para(text, True, after=3)
    p.paragraph_format.keep_with_next = True
    return p

def table(headers, rows, widths):
    t = doc.add_table(rows=1, cols=len(headers)); t.style = 'Table Grid'; t.autofit = False
    for c,w in zip(t.columns,widths): c.width = Cm(w)
    for idx, vals in enumerate([headers] + list(rows)):
        cells = t.rows[0].cells if idx == 0 else t.add_row().cells
        for c, txt, w in zip(cells, vals, widths):
            c.width = Cm(w)
            p = c.paragraphs[0]; p.paragraph_format.line_spacing = 1.5
            p.paragraph_format.space_before = Pt(0); p.paragraph_format.space_after = Pt(0)
            p.paragraph_format.widow_control = True
            p.alignment = WD_ALIGN_PARAGRAPH.LEFT
            r = p.add_run(str(txt)); r.font.name='Times New Roman'; r.font.size=Pt(13); r.bold = idx == 0
            r._element.get_or_add_rPr().rFonts.set(qn('w:eastAsia'), 'Times New Roman')
            tcPr = c._tc.get_or_add_tcPr()
            margins = OxmlElement('w:tcMar')
            for name in ['top','left','bottom','right']:
                e=OxmlElement('w:'+name);e.set(qn('w:w'),'65');e.set(qn('w:type'),'dxa');margins.append(e)
            tcPr.append(margins)
            if idx == 0:
                sh=OxmlElement('w:shd');sh.set(qn('w:fill'),'EEEEEE');tcPr.append(sh)
        trPr=t.rows[idx]._tr.get_or_add_trPr();trPr.append(OxmlElement('w:cantSplit'))
        if idx == 0:
            h=OxmlElement('w:tblHeader');trPr.append(h)
    para('').paragraph_format.line_spacing = 0.2
    return t

def pic(path, caption):
    p=doc.add_paragraph();p.alignment=WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.line_spacing=1;p.paragraph_format.space_after=Pt(0)
    p.add_run().add_picture(str(path),width=Cm(15.8))
    para(caption,center=True)

FONT=Path('C:/Windows/Fonts/times.ttf')
BOLD=Path('C:/Windows/Fonts/timesbd.ttf')
def diagram(name, size):
    im=Image.new('RGB',size,'white');dr=ImageDraw.Draw(im)
    def text(x,y,txt,sz=44,bold=False):
        f=ImageFont.truetype(str(BOLD if bold else FONT),sz)
        dr.multiline_text((x,y),txt,font=f,fill='black',anchor='mm',align='center',spacing=6)
    def box(x,y,w,h,txt,sz=44):
        dr.rounded_rectangle((x-w/2,y-h/2,x+w/2,y+h/2),radius=16,outline='black',width=3,fill='white')
        text(x,y,txt,sz)
    def arrow(points,label=None,lpos=None):
        dr.line(points,fill='black',width=3)
        import math
        (x0,y0),(x1,y1)=points[-2:];a=math.atan2(y1-y0,x1-x0)
        dr.polygon([(x1,y1),(x1-19*math.cos(a-.45),y1-19*math.sin(a-.45)),(x1-19*math.cos(a+.45),y1-19*math.sin(a+.45))],fill='black')
        if label and lpos:
            f=ImageFont.truetype(str(FONT),40);bbox=dr.textbbox(lpos,label,font=f,anchor='mm')
            dr.rectangle((bbox[0]-5,bbox[1]-4,bbox[2]+5,bbox[3]+4),fill='white');text(*lpos,label,40)
    return im,dr,text,box,arrow

im,dr,tx,bx,ar=diagram('states',(1600,800))
dr.ellipse((940,15,970,45),fill='black');ar([(970,30),(1130,30),(1130,85)],'e0',(1060,30))
bx(400,135,550,100,'S0. Nhập / sửa điều kiện')
bx(1130,135,550,100,'S1. Đang tìm kiếm')
ar([(675,135),(855,135)],'e7',(760,100))
bx(280,320,460,95,'S2. Có kết quả')
bx(800,320,460,95,'S3. Không có kết quả')
bx(1320,320,460,95,'S4. Lỗi xử lý')
ar([(930,185),(280,272)],'e1',(540,225))
ar([(1110,185),(800,272)],'e2',(890,225))
ar([(1300,185),(1320,272)],'e3',(1380,225))
tx(800,410,'Các nhánh quay lại (cùng mã là cùng một trạng thái)',42,True)
for y,left,right,label in [(500,'S2 / S3 / S4','S0','e4 / e5 / e6'),(620,'S2','S1','e8, e9'),(740,'S3 / S4','S1','e10 / e11, e12')]:
    bx(330,y,450,85,left);bx(1270,y,450,85,right)
    ar([(555,y),(1045,y)],label,(800,y-35))
im.save(WORK/'states.png')

im,dr,tx,bx,ar=diagram('causes',(1600,920))
bx(170,100,290,100,'C1');bx(170,270,290,100,'C2')
bx(600,185,340,120,'I1 = C1 AND C2',40)
ar([(315,100),(430,155)]);ar([(315,270),(430,215)])
bx(1260,80,560,100,'E1 = ¬I1')
ar([(770,155),(980,80)],'NOT',(875,85))
bx(170,480,290,100,'C3')
bx(600,480,340,120,'I2 = I1 AND C3',40)
ar([(600,245),(600,420)]);ar([(315,480),(430,480)])
bx(1260,300,560,110,'E2 = I1 AND ¬C3')
ar([(770,185),(865,185),(865,300),(980,300)])
ar([(315,480),(360,480),(360,355),(980,355)],'NOT C3',(810,355))
bx(170,760,290,100,'C4')
bx(1260,580,560,110,'E3 = I2 AND ¬C4')
bx(1260,820,560,110,'E4 = I2 AND C4')
ar([(770,480),(870,480),(870,580),(980,580)])
ar([(770,510),(820,510),(820,820),(980,820)])
ar([(315,760),(470,760),(470,635),(980,635)],'NOT C4',(680,635))
ar([(315,780),(520,780),(520,850),(980,850)])
im.save(WORK/'causes.png')

para('KIỂM TRA: ĐẢM BẢO CHẤT LƯỢNG PHẦN MỀM',True,True,style='Title')
para('Mã SV: K24DTCN115')
para('Họ tên: Nguyễn Đức Anh')
para('Tên đề tài: TRANG WEB XEM PHIM')
para('Tên 01 chức năng: Tìm kiếm phim',True)
sub('Kết quả cài đặt của chức năng')
para('Kết quả chỉ gồm phim AVAILABLE; các điều kiện tên, thể loại và năm kết hợp bằng AND. Từ khóa không phân biệt hoa/thường, có chuẩn hóa khoảng trắng.')
para('Dữ liệu mẫu: 8 phim khả dụng, 6 phim/trang. M1: Chạm đến bình minh; M8: Bản đồ những vì sao; M9: Phim chưa phát hành (UNAVAILABLE). Cả ba thuộc năm 2026; Phiêu lưu có mã 1.')
para('Các kết quả dưới đây là kết quả mong đợi, không phải kết quả đã chạy.')

heading('Câu 1: Xây dựng checklist web')
table(['Mã','Nội dung kiểm tra và tiêu chí đạt'],[
('W01','Mở trang: tải được danh sách ban đầu, không có lỗi ngoài dự kiến.'),
('W02','Từ khóa tiếng Việt: truyền đúng dấu, kết quả khớp từ khóa đã chuẩn hóa.'),
('W03','Lọc kết hợp: thỏa đồng thời tên, thể loại, năm; chỉ có phim AVAILABLE.'),
('W04','Không nhập điều kiện: tổng 8 phim, trang đầu hiển thị 6 phim.'),
('W05','Phân trang: giữ bộ lọc, không lặp hoặc bỏ sót phim khi dữ liệu ổn định.'),
('W06','Không có phim: thông báo rỗng, phân biệt với lỗi kết nối.'),
('W07','API/mạng lỗi: báo lỗi, kết thúc tải; không coi kết quả cũ là kết quả mới.'),
('W08','Gửi nhiều yêu cầu: chỉ kết quả của yêu cầu mới nhất được hiển thị.'),
('W09','Chrome/Edge: tìm kiếm, lọc và phân trang hoạt động nhất quán.')
],[1.35,14.57])

heading('Câu 2: Xây dựng checklist GUI',True)
para('Trả lời: Checklist kiểm tra giao diện và thao tác người dùng của chức năng Tìm kiếm phim.')
table(['Mã','Thành phần','Tiêu chí đạt'],[
('G01','Ô tìm kiếm trên thanh đầu trang.','Có một ô tìm kiếm; chữ gợi ý dễ hiểu, nhập và xóa được từ khóa tiếng Việt.'),
('G02','Danh sách thể loại.','Có lựa chọn tất cả; chỉ hiển thị thể loại ACTIVE, không có thể loại đã ẩn.'),
('G03','Ô năm phát hành.','Có nhãn rõ ràng; cho phép bỏ trống hoặc nhập năm hợp lệ.'),
('G04','Thao tác gửi tìm kiếm.','Nhấn Enter ở ô tìm kiếm và thao tác tìm/lọc đều sử dụng đúng điều kiện đang nhập.'),
('G05','Trạng thái đang tải.','Có dấu hiệu đang tìm kiếm; giao diện không làm người dùng hiểu nhầm đã có kết quả.'),
('G06','Danh sách phim.','Tên, ảnh, năm và thể loại đúng phim; các thẻ thống nhất, không chồng chữ hoặc vỡ bố cục.'),
('G07','Thông báo rỗng và lỗi.','Dễ nhìn, nội dung rõ ràng; phân biệt không tìm thấy phim với không tải được dữ liệu.'),
('G08','Nút phân trang và xóa lọc.','Không chuyển ra ngoài phạm vi trang; xóa lọc đưa điều kiện và trang về ban đầu.'),
('G09','Màn hình nhỏ và bàn phím.','Ở chiều rộng 390 px vẫn đọc và thao tác được; Tab đi tới các điều khiển hợp lý.')
],[1.35,5.0,9.57])

heading('Câu 3: Xây dựng checklist code',True)
para('Trả lời: Checklist rà soát mã nguồn xử lý tìm kiếm ở phía giao diện và máy chủ.')
table(['Mã','Nội dung kiểm tra','Tiêu chí đạt'],[
('C01','Kiểm tra tham số đầu vào.','Từ khóa tối đa 200 ký tự; năm 1000–9999; page ≥ 0; size từ 1 đến 50; genreId ≥ 1 nếu có.'),
('C02','Chuẩn hóa từ khóa.','Xử lý null/rỗng; bỏ khoảng trắng đầu/cuối, gộp khoảng trắng và không phân biệt hoa/thường.'),
('C03','Tạo điều kiện truy vấn.','Luôn lọc AVAILABLE; bổ sung từng điều kiện tùy chọn bằng AND, không biến chúng thành OR.'),
('C04','Xử lý thể loại.','Thể loại phải tồn tại và ACTIVE; giá trị không hợp lệ được từ chối, không gây lỗi không kiểm soát.'),
('C05','Ký tự đặc biệt và truy vấn.','Dùng truy vấn tham số; %, _ và ! được xử lý như ký tự của từ khóa, không mở rộng kết quả ngoài ý muốn.'),
('C06','Phân trang, sắp xếp.','Sắp xếp releaseYear giảm dần, sau đó movieId giảm dần; không trùng phim; đổi bộ lọc đưa page về 0.'),
('C07','Xử lý lỗi API.','Đầu vào sai trả lỗi 400; lỗi hệ thống có thông báo phù hợp, không lộ thông tin nội bộ.'),
('C08','Cập nhật trạng thái giao diện.','Dọn yêu cầu khi bộ lọc đổi; phản hồi cũ không cập nhật giao diện; luôn kết thúc trạng thái tải.'),
('C09','An toàn dữ liệu hiển thị.','Tên phim/từ khóa hiển thị như văn bản; không thực thi mã HTML hoặc JavaScript từ dữ liệu.')
],[1.35,4.8,9.77])

heading('Câu 4: Lập sơ đồ chuyển trạng thái',True)
para('Trả lời: Mô hình gồm 5 trạng thái S0–S4 và 13 cạnh e0–e12. Các nhánh quay lại được vẽ tách; các ô cùng mã biểu diễn cùng trạng thái.')
pic(WORK/'states.png','Hình 1. Sơ đồ chuyển trạng thái của chức năng Tìm kiếm phim')
table(['Cạnh','Chuyển trạng thái','Sự kiện / điều kiện và hành động'],[
('e0','Bắt đầu → S1','Mở trang, gửi yêu cầu lấy danh sách.'),
('e1','S1 → S2','Có phim: hiển thị kết quả, phân trang.'),
('e2','S1 → S3','Không có phim: thông báo rỗng.'),
('e3','S1 → S4','Lỗi mạng/xử lý: báo lỗi, kết thúc tải.'),
('e4/e5/e6','S2/S3/S4 → S0','Sửa điều kiện; các cạnh tương ứng lần lượt với S2, S3, S4.'),
('e7','S0 → S1','Gửi tìm kiếm, đặt trang về đầu.'),
('e8','S2 → S1','Chuyển trang hợp lệ, giữ bộ lọc.'),
('e9/e10/e11','S2/S3/S4 → S1','Xóa lọc, về trang đầu; tương ứng lần lượt với S2, S3, S4.'),
('e12','S4 → S1','Thử lại, giữ bộ lọc và số trang.')
],[2.8,4.6,8.52])

PATHS = {
 'P1':['e0','e1','e4','e7','e1'],
 'P2':['e0','e1','e4','e7','e2'],
 'P3':['e0','e1','e4','e7','e3'],
 'P4':['e0','e1','e8','e1'],
 'P5':['e0','e1','e4','e7','e1','e9','e1'],
 'P6':['e0','e1','e4','e7','e2','e5','e7','e1'],
 'P7':['e0','e1','e4','e7','e3','e6','e7','e1'],
 'P8':['e0','e1','e4','e7','e2','e10','e1'],
 'P9':['e0','e1','e4','e7','e3','e11','e1'],
 'P10':['e0','e1','e4','e7','e3','e12','e1'],
}
TESTS = [
 ('P1','Tìm có kết quả','Nhập “bình minh”, chọn Phiêu lưu, năm 2026; tìm kiếm.','Hiển thị M1; phim khớp từ khóa, thể loại và năm đã chọn.'),
 ('P2','Tìm không có kết quả','Nhập “zzzzkhongcophim”, để trống thể loại và năm; tìm kiếm.','Danh sách rỗng, hiện thông báo không có phim.'),
 ('P3','Lỗi khi tìm kiếm','Nhập “bình minh”; mô phỏng API trả 503 rồi tìm kiếm.','Hiển thị lỗi tải/xử lý và kết thúc trạng thái tải.'),
 ('P4','Chuyển trang','Mở trang không có bộ lọc; chuyển từ trang đầu sang trang tiếp theo.','Trang đầu có 6 phim, trang sau có 2 phim; tổng 8, không trùng phim giữa hai trang.'),
 ('P5','Xóa lọc từ kết quả','Tìm “bình minh” để có M1; thực hiện xóa bộ lọc.','Xóa điều kiện; về trang đầu với 6/8 phim khả dụng.'),
 ('P6','Sửa khi không có kết quả','Tìm “zzzzkhongcophim”; sửa thành “bình minh” rồi gửi lại.','Hiển thị M1; không còn thông báo danh sách rỗng.'),
 ('P7','Tìm lại sau lỗi','Gây lỗi 503 như P3; khôi phục API; tìm “những vì sao”.','Hiển thị M8; không còn thông báo lỗi.'),
 ('P8','Xóa lọc từ trạng thái rỗng','Tìm “zzzzkhongcophim” rồi xóa bộ lọc.','Về trang đầu, hiển thị 6 trong tổng số 8 phim.'),
 ('P9','Xóa lọc sau lỗi','Gây lỗi 503 như P3; khôi phục API rồi xóa bộ lọc.','Về danh sách ban đầu; thông báo lỗi biến mất.'),
 ('P10','Thử lại và giữ bộ lọc','Gây lỗi 503 như P3; khôi phục API rồi nhấn Thử lại.','Giữ bộ lọc “bình minh”; hiển thị M1, không còn lỗi.'),
]

heading('Câu 5: Xác định đường chạy phủ hết các cạnh và thiết kế test case',True)
para('Trả lời: P1–P10 phủ 13 cạnh e0–e12 của sơ đồ tại Câu 4. Mỗi ca mở trang thành công, dùng dữ liệu mẫu đầu bài. Lỗi 503 được mô phỏng khi chạy kiểm thử.')
for pid,title,steps,expected in TESTS[:5]:
    sub(f'TC-{pid} – {title}')
    para('Đường chạy: ' + ' → '.join(PATHS[pid]) + '.')
    para('Thao tác: ' + steps)
    para('Kết quả mong đợi: ' + expected)

heading('Câu 5: Các test case phục hồi và đối chiếu độ phủ',True)
for pid,title,steps,expected in TESTS[5:]:
    sub(f'TC-{pid} – {title}')
    para('Đường chạy: ' + ' → '.join(PATHS[pid]) + '.')
    para('Thao tác: ' + steps)
    para('Kết quả mong đợi: ' + expected)
para('Độ phủ: e0/e1/e4/e7 → P1; e2 → P2; e3 → P3; e8 → P4; e9 → P5; e5 → P6; e6 → P7; e10 → P8; e11 → P9; e12 → P10.',bold=True)
para('P1–P10 phủ 13/13 cạnh (100%) của mô hình. Đây là độ phủ thiết kế, không phải kết quả chạy test. Ca biên và tổ hợp điều kiện được bổ sung ở Câu 6, Câu 7.')

heading('Câu 6: Dùng kỹ thuật bảng quyết định để xác định test cases',True)
para('Trả lời: D1 là từ khóa hợp lệ (tối đa 200 ký tự hoặc rỗng). D2 là tham số khác hợp lệ: thể loại ACTIVE nếu chọn; năm 1000–9999 nếu có; page ≥ 0; size từ 1–50. D3 là xử lý thành công; D4 là có phim phù hợp.')
para('Quy ước: Đ = đúng; S = sai; “–” = không cần xét; X = thực hiện.')
table(['Điều kiện / hành động','R1','R2','R3','R4','R5'],[
('D1. Từ khóa hợp lệ','S','Đ','Đ','Đ','Đ'),
('D2. Tham số khác hợp lệ','–','S','Đ','Đ','Đ'),
('D3. Xử lý thành công','–','–','S','Đ','Đ'),
('D4. Có phim phù hợp','–','–','–','S','Đ'),
('A1. Từ chối đầu vào (400)','X','X','–','–','–'),
('A2. Thông báo lỗi xử lý','–','–','X','–','–'),
('A3. Thông báo không có phim','–','–','–','X','–'),
('A4. Hiển thị danh sách phim','–','–','–','–','X'),
],[7.42,1.7,1.7,1.7,1.7,1.7])
sub('Test cases tương ứng với năm quy tắc')
para('Mặc định: GET /api/movies, page = 0, size = 6; không lọc thể loại/năm trừ khi có ghi khác. Dữ liệu vượt giới hạn giao diện được gửi trực tiếp tới API.')
para('TC-D1/R1: keyword = 201 ký tự “a” → HTTP 400, từ chối đầu vào.')
para('TC-D2/R2: keyword = “bình minh”, year = 999 → HTTP 400.')
para('TC-D3/R3: keyword = “bình minh”, giả lập 503 → báo lỗi xử lý.')
para('TC-D4/R4: keyword = “zzzzkhongcophim” → HTTP 200, 0 kết quả.')
para('TC-D5/R5: “bình minh”, genreId = 1, year = 2026 → HTTP 200, M1.')
para('Ca biên bổ sung: từ khóa 200/201 ký tự; năm 999/1000/9999/10000; size 0/1/50/51. Giá trị trong miền hợp lệ được chấp nhận, ngoài miền trả 400.')

heading('Câu 7: Dùng kỹ thuật đồ thị nguyên nhân kết quả để xác định test cases',True)
para('Trả lời: Xác định nguyên nhân đầu vào, các nút trung gian và kết quả đầu ra; nối chúng bằng phép AND (∧), NOT (¬).')
para('C1: từ khóa hợp lệ. C2: thể loại, năm và phân trang hợp lệ. C3: xử lý yêu cầu thành công. C4: tồn tại phim phù hợp. Miền hợp lệ của C1, C2 giống D1, D2 tại Câu 6.')
para('E1: từ chối đầu vào, mã 400. E2: thông báo lỗi xử lý/kết nối. E3: trả danh sách rỗng và thông báo không có phim. E4: trả và hiển thị danh sách phim phù hợp.')
pic(WORK/'causes.png','Hình 2. Đồ thị nguyên nhân – kết quả của chức năng Tìm kiếm phim')
para('I1 = C1 ∧ C2 (đầu vào hợp lệ); I2 = I1 ∧ C3 (tìm kiếm hoàn tất). E1 = ¬I1; E2 = I1 ∧ ¬C3; E3 = I2 ∧ ¬C4; E4 = I2 ∧ C4.')
para('C3 chỉ được xét khi I1 đúng; C4 chỉ được xét khi I2 đúng. Mỗi lần xử lý chỉ có một kết quả E1–E4. Đồ thị thể hiện thứ tự kiểm tra, không yêu cầu thực hiện truy vấn khi đầu vào đã sai.')

heading('Câu 7: Chuyển đồ thị thành bảng và suy ra test cases',True)
table(['Nguyên nhân / kết quả','T1','T2','T3','T4','T5'],[
('C1. Từ khóa hợp lệ','0','1','1','1','1'),
('C2. Tham số khác hợp lệ','–','0','1','1','1'),
('C3. Xử lý thành công','–','–','0','1','1'),
('C4. Có phim phù hợp','–','–','–','0','1'),
('Kết quả được kích hoạt','E1','E1','E2','E3','E4'),
],[7.42,1.7,1.7,1.7,1.7,1.7])
para('Quy ước: 1 = đúng; 0 = sai; “–” = không cần xét. Với page = 0, size = 6 và không lọc năm/thể loại trừ khi có ghi khác, suy ra các test case sau:')
table(['Mã / tổ hợp','Dữ liệu kiểm thử','Kết quả mong đợi'],[
('TC-N1 / T1','keyword = 201 ký tự “a”.','E1: HTTP 400; từ chối từ khóa quá dài.'),
('TC-N2 / T2','keyword = “bình minh”; genreId = 4, thể loại INACTIVE.','E1: HTTP 400; từ chối thể loại đã ẩn.'),
('TC-N3 / T3','keyword = “bình minh”; mô phỏng mất kết nối khi gửi yêu cầu.','E2: thông báo lỗi mạng; kết thúc trạng thái đang tải.'),
('TC-N4 / T4','keyword = “Phim chưa phát hành”.','E3: HTTP 200, danh sách rỗng; M9 không được trả về vì UNAVAILABLE.'),
('TC-N5 / T5','keyword = “  BÌNH   MINH  ”; genreId = 1; year = 2026.','E4: HTTP 200, trả M1 sau chuẩn hóa khoảng trắng và chữ hoa/thường.')
],[2.4,6.5,7.02])
para('Các ca T1–T5 bao phủ cả bốn kết quả, đồng thời tách hai nguyên nhân đầu vào sai. Kết hợp với P1–P10 và các ca biên giúp kiểm tra luồng thao tác, quy tắc dữ liệu và kết quả tìm kiếm.')

# Retain all original styles and section properties; only replace authored body.
doc.core_properties.title='Đảm bảo chất lượng phần mềm – Tìm kiếm phim'
doc.core_properties.subject='Bài làm trả lời Câu 1 đến Câu 7'
doc.core_properties.author='Nguyễn Đức Anh'
doc.core_properties.keywords='Tìm kiếm phim, checklist, kiểm thử, bảng quyết định'
doc.save(OUT)
# Restore untouched package parts byte for byte after python-docx serialization.
editable={'word/document.xml','word/_rels/document.xml.rels','docProps/core.xml','[Content_Types].xml'}
with zipfile.ZipFile(REF) as original, zipfile.ZipFile(OUT) as generated:
    package={n:generated.read(n) for n in generated.namelist()}
    for name in original.namelist():
        if name not in editable: package[name]=original.read(name)
with zipfile.ZipFile(OUT,'w',zipfile.ZIP_DEFLATED) as target:
    for name,data in package.items(): target.writestr(name,data)
assert hashlib.sha256(SOURCE.read_bytes()).hexdigest() == source_hash

covered={e for path in PATHS.values() for e in path}
assert covered == {f'e{i}' for i in range(13)}
edges={'e0':('START','S1'),'e1':('S1','S2'),'e2':('S1','S3'),'e3':('S1','S4'),'e4':('S2','S0'),'e5':('S3','S0'),'e6':('S4','S0'),'e7':('S0','S1'),'e8':('S2','S1'),'e9':('S2','S1'),'e10':('S3','S1'),'e11':('S4','S1'),'e12':('S4','S1')}
for name,path in PATHS.items():
    state='START'
    for e in path:
        assert edges[e][0]==state,(name,e,state)
        state=edges[e][1]

with zipfile.ZipFile(REF) as z:
    inventory={n:{'sha256':hashlib.sha256(z.read(n)).hexdigest(),'size':len(z.read(n))} for n in z.namelist()}
(WORK/'reference-inventory.json').write_text(json.dumps(inventory,indent=2),encoding='utf-8')
with zipfile.ZipFile(OUT) as z:
    parts=set(z.namelist())
    preserved=[n for n,v in inventory.items() if n in parts and hashlib.sha256(z.read(n)).hexdigest()==v['sha256']]
    changed=[n for n,v in inventory.items() if n in parts and hashlib.sha256(z.read(n)).hexdigest()!=v['sha256']]
    missing=sorted(set(inventory)-parts)
assert not missing,missing
review=Document(OUT)
assert all(r.font.size is None or r.font.size.pt==13 for p in review.paragraphs for r in p.runs)
assert all(r.font.size is None or r.font.size.pt==13 for t in review.tables for row in t.rows for c in row.cells for p in c.paragraphs for r in p.runs)
manifest={'source':str(SOURCE),'source_sha256':source_hash,'output':str(OUT),'paragraphs':len(review.paragraphs),'tables':len(review.tables),'inline_shapes':len(review.inline_shapes),'preserved_parts':preserved,'changed_parts':changed,'missing_parts':missing,'edge_coverage':sorted(covered),'runtime_application_tests':'not executed; document contains test designs and expected results'}
(WORK/'verification.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
(WORK/'artifact.md').write_text('''# Reference contract\n\nReference: reference.docx, retained copy of N02 Nguyễn Đức Anh - K24DTCN115.docx.\n\nA4 portrait, 2.54 cm margins. Times New Roman 13 pt throughout body and tables; line spacing 1.5. Centered bold report title; bold question headings; bordered tables. Retain section properties and reference style definitions. No separate cover or decorative header is added.\n\nThe complete original body is the permitted content replacement slot because this is a new assignment answering seven different questions. Existing diagram parts remain in the package, and new state and cause diagrams are inserted into the replacement body. Core title and subject are updated. Unrelated package parts must be retained.\n\nReference inventory with part hashes is in reference-inventory.json. Current package comparisons and content checks are in verification.json. Original source must retain its SHA-256. Render final pages and inspect tables, diagrams, typography and page transitions before delivery. Application runtime checks are outside this task; all test outcomes in the assignment are explicitly expected results.\n''',encoding='utf-8')
print(json.dumps({'output':str(OUT),'paragraphs':len(review.paragraphs),'tables':len(review.tables),'edges':len(covered),'changed_parts':changed},ensure_ascii=False))
