from pathlib import Path
import sys, hashlib, json
from copy import deepcopy
from PIL import Image, ImageDraw, ImageFont
from docx import Document
from docx.shared import Cm, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.section import WD_SECTION_START, WD_ORIENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

sys.stdout.reconfigure(encoding='utf-8')
ROOT = Path(__file__).resolve().parents[2]
WORK = Path(__file__).resolve().parent
SOURCE = next(ROOT.glob('Đăng ký*.docx'))
OUTPUT = ROOT / 'BT2 - Biểu đồ lớp và ERD SportHub - Nguyễn Đức Anh - K24DTCN115.docx'
SOURCE_HASH = hashlib.sha256(SOURCE.read_bytes()).hexdigest()
WORK.mkdir(exist_ok=True, parents=True)
(WORK / 'artifact.md').write_text('''# SportHub BT2 document specification
Source: existing topic registration DOCX; source remains unchanged.
Identity: Nguyen Duc Anh, K24DTCN115, Ky thuat lap trinh huong doi tuong.
Layout: A4 portrait; top/bottom 1.8 cm, left 2.2 cm, right 2 cm.
Body: Times New Roman 13 pt, inherited 1.07917 line spacing, 4 pt after.
Title: centered 16 pt bold; headings black 14 pt bold.
Authoring: derive package from source and retain styles/theme/settings.
Edit slots: replace topic-registration body with BT2 report contents.
New page patterns: two A4 landscape diagram pages, same margins;
portrait explanatory and data-dictionary pages, 10.5-12 pt table text.
Repeated elements: report footer with PAGE field; table headers repeat;
keep rows intact, light gray table-header shading, thin black grid.
No invented institution, class name or teacher identity.
Figures: two original deterministic raster UML/ERD drawings at 2550 px wide.
Content: seven proposed domain entities/tables; explain all eight associations;
separate booking state, payment record and equipment handover/return.
Scope: proposed design from current local documents, not implemented code.
Verification: source hash, DOCX structure and text, render all pages and inspect.
''', encoding='utf-8')

FONTS = Path('C:/Windows/Fonts')
def font(n=32, bold=False): return ImageFont.truetype(str(FONTS / ('timesbd.ttf' if bold else 'times.ttf')), n)

BOXES = {
 'User':(40,100,550,475), 'Court':(1010,100,600,410),
 'CourtClosure':(1970,100,540,430), 'Booking':(1010,760,600,690),
 'PaymentRecord':(40,1010,550,430), 'RentalAllocation':(1970,650,540,400),
 'EquipmentType':(1970,1120,540,340)
}
UML = {
 'User':(['- id: Long','- fullName: String','- email: String','- passwordHash: String','- role: Role','- active: boolean'],['+ isAdmin(): boolean','+ deactivate(): void']),
 'Court':(['- id: Long','- name: String','- hourlyPrice: BigDecimal','- active: boolean'],['+ changePrice(price): void','+ deactivate(): void']),
 'CourtClosure':(['- id: Long','- startsAt: LocalDateTime','- endsAt: LocalDateTime','- reason: String'],['+ overlaps(start, end): boolean']),
 'Booking':(['- id: Long','- bookingCode: String','- startsAt: LocalDateTime','- endsAt: LocalDateTime','- totalAmount: BigDecimal','- status: BookingStatus'],['+ calculateTotal(): BigDecimal','+ cancel(reason): void','+ checkIn(): void','+ complete(): void']),
 'PaymentRecord':(['- id: Long','- amount: BigDecimal','- method: PaymentMethod','- collectedAt: LocalDateTime'],['+ matchesTotal(total): boolean']),
 'RentalAllocation':(['- quantity: int','- unitPriceSnapshot: BigDecimal','- handedOverQuantity: int','- returnedQuantity: int'],['+ handOverAll(): void','+ returnAll(): void']),
 'EquipmentType':(['- id: Long','- totalQuantity: int','- rentalPrice: BigDecimal','- active: boolean'],['+ changePrice(price): void'])
}
ERD = {
 'User':('users',['PK id: BIGINT','UQ email: VARCHAR(254)','full_name: VARCHAR(100)','password_hash: VARCHAR(255)','role: VARCHAR(20)','active: BOOLEAN']),
 'Court':('courts',['PK id: BIGINT','name: VARCHAR(100)','hourly_price: NUMERIC(12,2)','active: BOOLEAN']),
 'CourtClosure':('court_closures',['PK id: BIGINT','FK court_id → courts.id','FK created_by → users.id','starts_at / ends_at: TIMESTAMP','reason: VARCHAR(255)']),
 'Booking':('bookings',['PK id: BIGINT','UQ booking_code: VARCHAR(30)','FK customer_id → users.id','FK court_id → courts.id','starts_at / ends_at: TIMESTAMP','total_amount: NUMERIC(12,2)','status: VARCHAR(20)','request_key: VARCHAR(64)','UQ (customer_id, request_key)']),
 'PaymentRecord':('payment_records',['PK id: BIGINT','FK,UQ booking_id → bookings.id','FK collected_by → users.id','amount: NUMERIC(12,2)','method: VARCHAR(10)','collected_at: TIMESTAMP']),
 'RentalAllocation':('rental_allocations',['PK id: BIGINT','FK booking_id → bookings.id','FK equipment_type_id','quantity: INTEGER','UQ (booking_id, equipment_type_id)']),
 'EquipmentType':('equipment_types',['PK id: BIGINT','name: VARCHAR(100)','total_quantity: INTEGER','rental_price: NUMERIC(12,2)'])
}

def diagram(kind):
 im=Image.new('RGB',(2550,1530),'white'); d=ImageDraw.Draw(im)
 def label(x,y,t,anchor='mm',n=31):
  box=d.textbbox((x,y),t,font=font(n),anchor=anchor)
  d.rectangle((box[0]-7,box[1]-3,box[2]+7,box[3]+3),fill='white')
  d.text((x,y),t,font=font(n),fill='black',anchor=anchor)
 def edge(points,labels):
  d.line(points,fill='#242424',width=3)
  for x,y,t in labels: label(x,y,t)
 # Associations use endpoint multiplicity; no arrow implies a bidirectional domain association.
 edge([(315,100),(315,32),(2240,32),(2240,100)],[(360,64,'1'),(2170,65,'0..*'),(1270,32,'tạo lịch đóng sân')])
 edge([(1610,300),(1970,300)],[(1650,271,'1'),(1917,271,'0..*'),(1785,300,'có lịch đóng')])
 edge([(1310,510),(1310,760)],[(1343,550,'1'),(1360,714,'0..*'),(1310,624,'được đặt trong')])
 edge([(590,360),(760,360),(760,855),(1010,855)],[(627,330,'1'),(958,820,'0..*'),(760,620,'đặt sân')])
 edge([(315,575),(315,1010)],[(350,618,'1'),(366,965,'0..*'),(315,790,'xác nhận thu tiền')])
 edge([(1010,1215),(590,1215)],[(970,1175,'1'),(640,1175,'0..1'),(800,1215,'thanh toán')])
 edge([(1610,970),(1770,970),(1770,822),(1970,822)],[(1652,930,'1'),(1920,782,'0..*'),(1770,880,'gồm')])
 edge([(2240,1120),(2240,1050)],[(2280,1100,'1'),(2320,1067,'0..*')])
 for key,(x,y,w,h) in BOXES.items():
  title=key if kind=='uml' else ERD[key][0]
  attrs,methods=UML[key] if kind=='uml' else (ERD[key][1],[])
  d.rectangle((x,y,x+w,y+h),fill='white',outline='#202020',width=3)
  d.rectangle((x+2,y+2,x+w-2,y+66),fill='#e8edf2')
  d.line((x,y+68,x+w,y+68),fill='#202020',width=2)
  label(x+w/2,y+35,title,n=37)
  yy=y+88
  for t in attrs:
   fs=31
   while d.textlength(t,font=font(fs))>w-32: fs-=1
   d.text((x+16,yy),t,font=font(fs),fill='black'); yy+=42
  if methods:
   yy+=7; d.line((x,yy,x+w,yy),fill='#202020',width=2); yy+=12
   for t in methods: d.text((x+16,yy),t,font=font(30),fill='black'); yy+=41
 label(1250,1499,'1: đúng một    |    0..1: không hoặc một    |    0..*: không hoặc nhiều',n=30)
 p=WORK / (kind+'.png'); im.save(p,dpi=(260,260)); return p

UML_IMAGE=diagram('uml'); ERD_IMAGE=diagram('erd')
doc=Document(SOURCE)
body=doc._element.body
for el in list(body):
 if el.tag!=qn('w:sectPr'): body.remove(el)
sec=doc.sections[0]
for part in (sec.header,sec.footer):
 for p in part.paragraphs: p.clear()
for name in ['Normal','Title','Heading 1','Heading 2','Caption']:
 s=doc.styles[name]; s.font.name='Times New Roman'; s.font.color.rgb=RGBColor(0,0,0)
 s.element.get_or_add_rPr().rFonts.set(qn('w:eastAsia'),'Times New Roman')
 for attr in ['asciiTheme','hAnsiTheme','eastAsiaTheme','cstheme']:
  s.element.rPr.rFonts.attrib.pop(qn('w:'+attr),None)
doc.styles['Normal'].font.size=Pt(13)
doc.styles['Normal'].paragraph_format.space_after=Pt(4)
doc.styles['Normal'].paragraph_format.line_spacing=1.0791666666667
for name,size in [('Heading 1',14),('Heading 2',13)]:
 s=doc.styles[name]; s.font.size=Pt(size); s.font.bold=True
 s.paragraph_format.space_before=Pt(8); s.paragraph_format.space_after=Pt(5)
 s.paragraph_format.keep_with_next=True
doc.styles['Caption'].font.size=Pt(11)
for s in doc.sections:
 s.top_margin=Cm(1.8); s.bottom_margin=Cm(1.8); s.left_margin=Cm(2.2); s.right_margin=Cm(2)
p=sec.footer.paragraphs[0]; p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run('SportHub • BT2   |   '); r.font.size=Pt(10)
field=OxmlElement('w:fldSimple'); field.set(qn('w:instr'),'PAGE'); p._p.append(field)
update=OxmlElement('w:updateFields'); update.set(qn('w:val'),'true'); doc.settings.element.append(update)

def para(t='',bold=False,align=None,size=None):
 p=doc.add_paragraph(); r=p.add_run(t); r.bold=bold
 if size: r.font.size=Pt(size)
 if align is not None: p.alignment=align
 p.paragraph_format.widow_control=True
 return p
def heading(t): return doc.add_paragraph(t,'Heading 1')
def sub(t): return doc.add_paragraph(t,'Heading 2')
def page(): doc.add_page_break()
def orient(landscape):
 s=doc.add_section(WD_SECTION_START.NEW_PAGE)
 s.orientation=WD_ORIENT.LANDSCAPE if landscape else WD_ORIENT.PORTRAIT
 s.page_width=Cm(29.7 if landscape else 21); s.page_height=Cm(21 if landscape else 29.7)
 s.top_margin=Cm(1.8); s.bottom_margin=Cm(1.8); s.left_margin=Cm(2.2); s.right_margin=Cm(2)
 return s
def table(headers,rows,widths=None,size=11.5):
 t=doc.add_table(rows=1, cols=len(headers)); t.style='Table Grid'; t.autofit=False
 if widths:
  for c,w in zip(t.columns,widths): c.width=Cm(w)
 for i,title in enumerate(headers): t.rows[0].cells[i].text=title
 for values in rows:
  cells=t.add_row().cells
  for c,val in zip(cells,values): c.text=str(val)
 for ri,row in enumerate(t.rows):
  trpr=row._tr.get_or_add_trPr(); trpr.append(OxmlElement('w:cantSplit'))
  if ri==0:
   rep=OxmlElement('w:tblHeader'); trpr.append(rep)
  for ci,c in enumerate(row.cells):
   if widths: c.width=Cm(widths[ci])
   if ri==0:
    sh=OxmlElement('w:shd'); sh.set(qn('w:fill'),'ECECEC'); c._tc.get_or_add_tcPr().append(sh)
   for p in c.paragraphs:
    p.paragraph_format.space_after=Pt(3); p.paragraph_format.space_before=Pt(2); p.paragraph_format.line_spacing=1.0
    for r in p.runs: r.font.name='Times New Roman'; r.font.size=Pt(size); r.bold=(ri==0)
 doc.add_paragraph().paragraph_format.space_after=Pt(0)
 return t
def dictionary(title,rows):
 sub(title); table(['Thuộc tính / kiểu dữ liệu','Ràng buộc và ý nghĩa'],rows,[6.2,10.6],11.5)

para('BÀI TẬP 2',True,WD_ALIGN_PARAGRAPH.CENTER,16)
para('BIỂU ĐỒ LỚP VÀ LƯỢC ĐỒ CƠ SỞ DỮ LIỆU',True,WD_ALIGN_PARAGRAPH.CENTER,16)
para('SPORTHUB – ĐẶT SÂN THỂ THAO VÀ THUÊ DỤNG CỤ',True,WD_ALIGN_PARAGRAPH.CENTER,14)
para('Môn học: Kỹ thuật lập trình hướng đối tượng',align=WD_ALIGN_PARAGRAPH.CENTER)
para('Sinh viên: Nguyễn Đức Anh     |     Mã sinh viên: K24DTCN115',align=WD_ALIGN_PARAGRAPH.CENTER)
heading('1. GIỚI THIỆU BÀI TOÁN')
para('SportHub là ứng dụng web hỗ trợ một cơ sở thể thao quản lý đặt sân và cho thuê dụng cụ theo khung giờ. Khách hàng xem lịch sân, tạo đơn đặt sân, chọn dụng cụ và theo dõi đơn. Quản trị viên quản lý sân, dụng cụ, lịch đóng sân; nhận khách, giao – nhận dụng cụ và xác nhận thu tiền.')
para('Báo cáo trình bày thiết kế đề xuất dựa trên bản đăng ký đề tài và tài liệu DE_XUAT_DU_AN.md hiện có. Biểu đồ mô tả mô hình miền và CSDL logic để phục vụ triển khai; chưa phải cấu trúc được trích xuất từ mã nguồn hoặc CSDL đang chạy.')
sub('1.1. Phạm vi thiết kế')
para('Mỗi đơn đặt một sân, có thể kèm nhiều loại dụng cụ. Khung giờ cố định 60 phút, bắt đầu theo giờ tròn; cơ sở mở cửa 06:00–22:00. Dụng cụ được thuê theo lượt của đơn, giao và trả toàn bộ từng dòng. Thanh toán tiền mặt một lần, đủ số tiền của đơn; không tích hợp thanh toán trực tuyến trong phạm vi báo cáo.')
table(['Tác nhân','Trách nhiệm'],[
 ('Khách hàng (CUSTOMER)','Đăng ký, đăng nhập; xem sân/lịch; đặt sân và dụng cụ; xem, hủy đơn của mình theo quy định.'),
 ('Quản trị viên (ADMIN)','Quản lý sân, dụng cụ và lịch đóng; xử lý nhận khách, giao/trả dụng cụ, thu tiền; xem thống kê cơ bản.')],[4.4,12.4],12)
sub('1.2. Các nội dung chính')
para('Phần 2: biểu đồ lớp, ý nghĩa và phương thức của các lớp. Phần 3: ERD, từ điển dữ liệu của 7 bảng và các quan hệ. Phần 4: ràng buộc nghiệp vụ và ví dụ kiểm tra tính nhất quán.')

orient(True)
heading('2. BIỂU ĐỒ LỚP (CLASS DIAGRAM)')
para('Hình 1 mô tả 7 lớp thực thể chính. Các thuộc tính tiêu biểu và phương thức nghiệp vụ được rút gọn để sơ đồ dễ đọc.',size=11.5)
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER; p.add_run().add_picture(str(UML_IMAGE),width=Cm(25.0))
para('Hình 1. Biểu đồ lớp miền của SportHub. Dấu “−”: private; dấu “+”: public. Các đường nối là quan hệ kết hợp.',align=WD_ALIGN_PARAGRAPH.CENTER,size=11)

orient(False)
heading('2.1. CHÚ THÍCH VÀ Ý NGHĨA CÁC LỚP')
table(['Lớp / bảng tương ứng','Vai trò trong bài toán'],[
 ('User\nusers','Lưu tài khoản, thông tin định danh và vai trò. Một tài khoản khách có thể tạo nhiều đơn; tài khoản quản trị có thể tạo lịch đóng sân và xác nhận thu tiền.'),
 ('Court\ncourts','Đại diện một sân có thể đặt, gồm tên, ảnh, giá một giờ và trạng thái hoạt động. Sân có nhiều đơn ở các thời điểm khác nhau.'),
 ('CourtClosure\ncourt_closures','Lưu khoảng thời gian sân tạm ngừng phục vụ và lý do, ví dụ bảo trì. Mỗi lịch đóng gắn với một sân và người quản trị tạo lịch.'),
 ('Booking\nbookings','Lớp trung tâm, ghi khách hàng, sân, thời gian, trạng thái sử dụng và tổng tiền. Lưu giá/tên sân tại lúc đặt để giữ lịch sử khi thông tin sân thay đổi.'),
 ('EquipmentType\nequipment_types','Quản lý từng loại dụng cụ theo tổng số lượng và giá thuê một lượt, ví dụ vợt cầu lông hoặc bóng. Không theo dõi mã riêng cho từng vật dụng.'),
 ('RentalAllocation\nrental_allocations','Chi tiết thuê một loại dụng cụ trong một đơn. Lưu số lượng đặt, số đã giao, số đã trả và giá tại thời điểm đặt. Giải quyết quan hệ nhiều–nhiều giữa đơn và loại dụng cụ.'),
 ('PaymentRecord\npayment_records','Biên nhận thu tiền của một đơn: số tiền, phương thức, thời điểm và người thu. Một đơn có tối đa một biên nhận; chưa có biên nhận nghĩa là chưa thanh toán.')],[4.2,12.6],12)
sub('Quan hệ giữa các lớp')
para('User 1—0..* Booking; Court 1—0..* Booking; Court 1—0..* CourtClosure; User 1—0..* CourtClosure; Booking 1—0..* RentalAllocation; EquipmentType 1—0..* RentalAllocation; Booking 1—0..1 PaymentRecord; User 1—0..* PaymentRecord.')
para('Bội số phía cha bằng 1 nghĩa là mỗi đối tượng con phải thuộc đúng một đối tượng cha. Bội số 0..* cho phép đối tượng cha chưa có bản ghi con. Riêng biên nhận là tùy chọn và duy nhất đối với mỗi đơn.')

page(); heading('2.2. PHƯƠNG THỨC VÀ THIẾT KẾ HƯỚNG ĐỐI TƯỢNG')
table(['Lớp','Phương thức tiêu biểu và điều kiện'],[
 ('User','isAdmin(): kiểm tra vai trò quản trị. deactivate(): ngừng sử dụng tài khoản, giữ lịch sử đặt/thu tiền.'),
 ('Court','changePrice(price): đổi giá với price > 0. deactivate(): ngừng nhận đơn mới cho sân, giữ dữ liệu đơn cũ.'),
 ('CourtClosure','overlaps(start, end): kiểm tra khoảng đóng sân có giao với khoảng đặt dự kiến hay không.'),
 ('Booking','calculateTotal(): cộng tiền sân và tiền thuê. cancel(reason): hủy đơn hợp lệ. checkIn(): chuyển sang đang sử dụng. complete(): hoàn tất sau khi trả đủ và thu đủ tiền.'),
 ('EquipmentType','changePrice(price): đổi giá thuê với price ≥ 0; giá mới chỉ áp dụng cho lượt đặt tiếp theo.'),
 ('RentalAllocation','handOverAll(): giao đủ số lượng đã đặt khi nhận khách. returnAll(): nhận lại đủ số lượng đã giao; ngăn trả vượt số đã giao.'),
 ('PaymentRecord','matchesTotal(total): đối chiếu số thu với tổng tiền đơn; việc kiểm tra người thu và lưu biên nhận thuộc dịch vụ nghiệp vụ.')],[3.7,13.1],11.5)
sub('Áp dụng tính đóng gói và phân chia trách nhiệm')
para('Thuộc tính được đặt private, cập nhật qua phương thức có kiểm tra điều kiện. Trạng thái đơn không được thay đổi tùy ý bằng setter công khai. Tham chiếu đối tượng User/Court trong mô hình lớp được ánh xạ thành khóa ngoại customer_id/court_id trong CSDL.')
para('Các kiểm tra liên quan nhiều bản ghi như trùng lịch sân, lượng dụng cụ khả dụng và thu tiền được điều phối tại lớp dịch vụ, trong giao dịch CSDL. Repository đảm nhiệm truy xuất dữ liệu; Controller tiếp nhận yêu cầu và gọi dịch vụ. Biểu đồ lớp miền tập trung vào 7 thực thể, không liệt kê các lớp kỹ thuật này.')
para('Hai vai trò dùng chung lớp User và thuộc tính role vì cấu trúc tài khoản giống nhau. Thiết kế không cần tạo lớp con Customer/Admin chỉ để phân quyền. Ba trạng thái sử dụng, thu tiền và giao/trả dụng cụ được quản lý riêng để tránh mâu thuẫn.')
sub('Các kiểu liệt kê')
para('Role = {CUSTOMER, ADMIN}; BookingStatus = {CONFIRMED, IN_USE, COMPLETED, CANCELLED}; PaymentMethod = {CASH}. Trạng thái thanh toán UNPAID/PAID được suy ra từ biên nhận, không lưu thêm trong Booking.')

orient(True); heading('3. LƯỢC ĐỒ CƠ SỞ DỮ LIỆU (ERD)')
para('Hình 2 thể hiện 7 bảng, khóa và bội số quan hệ. Sơ đồ chọn các cột chính; danh sách đầy đủ nằm trong từ điển dữ liệu.',size=11.5)
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER; p.add_run().add_picture(str(ERD_IMAGE),width=Cm(25.0))
para('Hình 2. ERD logic. PK: khóa chính; FK: khóa ngoại; UQ: duy nhất. rental_allocations.equipment_type_id → equipment_types.id.',align=WD_ALIGN_PARAGRAPH.CENTER,size=11)

orient(False); heading('3.1. QUY ƯỚC VÀ CÁC BẢNG DANH MỤC')
para('Thiết kế dùng PostgreSQL, tên bảng/cột dạng snake_case. Kiểu và độ dài dưới đây là đề xuất triển khai. PK id dùng BIGINT tự sinh. NN = NOT NULL; NULL = có thể để trống. Mọi cột mặc định NN, trừ cột ghi rõ NULL. Thời gian nghiệp vụ thống nhất múi giờ Việt Nam (Asia/Ho_Chi_Minh); số tiền dùng NUMERIC(12,2), đơn vị VNĐ.',size=12)
dictionary('a) users – Tài khoản người dùng',[
 ('id: BIGINT','PK; tự sinh.'),('full_name: VARCHAR(100)','Họ và tên người dùng.'),
 ('email: VARCHAR(254)','UQ; trim và chuyển chữ thường trước khi lưu/so sánh.'),
 ('password_hash: VARCHAR(255)','Mật khẩu đã băm; không lưu mật khẩu rõ.'),
 ('role: VARCHAR(20)','CHECK thuộc CUSTOMER hoặc ADMIN.'),
 ('active: BOOLEAN','Mặc định TRUE; ngừng tài khoản bằng FALSE.'),
 ('created_at: TIMESTAMP','Thời điểm tạo tài khoản.')])
dictionary('b) courts – Danh sách sân',[
 ('id: BIGINT','PK; tự sinh.'),('name: VARCHAR(100)','Tên sân hiển thị.'),
 ('image_url: VARCHAR(500)','NULL; đường dẫn ảnh sân hoặc tài nguyên ảnh tĩnh.'),
 ('hourly_price: NUMERIC(12,2)','CHECK > 0; giá sân cho một giờ.'),
 ('active: BOOLEAN','Mặc định TRUE; FALSE nghĩa là ngừng nhận đặt mới.'),
 ('created_at: TIMESTAMP','Thời điểm thêm sân.')])

page(); heading('3.2. LỊCH ĐÓNG SÂN VÀ LOẠI DỤNG CỤ')
dictionary('c) court_closures – Lịch đóng sân',[
 ('id: BIGINT','PK; tự sinh.'),('court_id: BIGINT','FK → courts(id); sân bị đóng.'),
 ('starts_at: TIMESTAMP','Thời điểm bắt đầu đóng sân.'),('ends_at: TIMESTAMP','Thời điểm kết thúc; CHECK starts_at < ends_at.'),
 ('reason: VARCHAR(255)','Lý do đóng sân, ví dụ bảo trì hoặc sự kiện riêng.'),
 ('created_by: BIGINT','FK → users(id); dịch vụ kiểm tra người tạo có role ADMIN.'),
 ('created_at: TIMESTAMP','Thời điểm tạo lịch đóng sân.')])
para('Khi tạo lịch đóng, từ chối khoảng giao với đơn đang CONFIRMED hoặc IN_USE; không tự hủy các đơn đã có. Khi đặt sân, từ chối khung giờ giao với bất kỳ khoảng đóng nào của sân.',size=12)
dictionary('d) equipment_types – Các loại dụng cụ',[
 ('id: BIGINT','PK; tự sinh.'),('name: VARCHAR(100)','Tên loại dụng cụ, ví dụ vợt cầu lông.'),
 ('total_quantity: INTEGER','CHECK ≥ 0; tổng số dụng cụ của loại đó.'),
 ('rental_price: NUMERIC(12,2)','CHECK ≥ 0; giá thuê một dụng cụ cho một lượt đặt.'),
 ('active: BOOLEAN','Mặc định TRUE; FALSE nghĩa là ngừng nhận thuê mới.'),
 ('created_at: TIMESTAMP','Thời điểm thêm loại dụng cụ.')])
para('Số lượng khả dụng được tính từ tổng số lượng và các lượt thuê đang giữ chỗ/đang sử dụng, không lưu một cột available_quantity độc lập. Khi giảm tổng số lượng, phải kiểm tra các cam kết thuê còn hiệu lực và số đang cầm chưa trả.',size=12)

page(); heading('3.3. bookings – ĐƠN ĐẶT SÂN')
para('Mỗi bản ghi ứng với một khách hàng đặt một sân trong một khung giờ. Dụng cụ và thu tiền được lưu ở bảng con.',size=12)
table(['Thuộc tính / kiểu dữ liệu','Ràng buộc và ý nghĩa'],[
 ('id: BIGINT','PK; tự sinh.'),('booking_code: VARCHAR(30)','UQ; mã đơn để khách và quản trị tra cứu.'),
 ('customer_id: BIGINT','FK → users(id); tài khoản khách đặt đơn.'),('court_id: BIGINT','FK → courts(id); sân được đặt.'),
 ('court_name_snapshot: VARCHAR(100)','Tên sân tại thời điểm đặt.'),('starts_at: TIMESTAMP','Giờ bắt đầu; theo giờ tròn, trong giờ mở cửa.'),
 ('ends_at: TIMESTAMP','Bằng starts_at + 60 phút; CHECK starts_at < ends_at.'),
 ('court_price_snapshot: NUMERIC(12,2)','Giá sân một giờ tại lúc đặt; CHECK > 0.'),
 ('rental_subtotal: NUMERIC(12,2)','Tổng tiền các dòng thuê; mặc định 0, CHECK ≥ 0.'),
 ('total_amount: NUMERIC(12,2)','Tiền sân + rental_subtotal; CHECK > 0.'),
 ('status: VARCHAR(20)','CHECK thuộc CONFIRMED, IN_USE, COMPLETED, CANCELLED.'),
 ('cancelled_reason: VARCHAR(255)','NULL khi chưa hủy; ghi lý do khi hủy đơn.'),
 ('request_key: VARCHAR(64)','Chống tạo đơn lặp; UQ kết hợp với customer_id.'),
 ('request_fingerprint: VARCHAR(64)','Dấu vân tay SHA-256 của nội dung đặt đã chuẩn hóa.'),
 ('created_at: TIMESTAMP','Thời điểm tạo đơn.'),('checked_in_at: TIMESTAMP','NULL; thời điểm nhận khách.'),
 ('completed_at: TIMESTAMP','NULL; thời điểm hoàn tất đơn.'),('cancelled_at: TIMESTAMP','NULL; thời điểm hủy đơn.')],[6.2,10.6],11.2)
para('UNIQUE(customer_id, request_key): cùng khách gửi lại cùng khóa và nội dung thì trả đơn cũ; cùng khóa nhưng nội dung khác thì từ chối. Giá snapshot giữ nguyên để đơn cũ không đổi tiền khi danh mục thay đổi.',size=11.5)

page(); heading('3.4. CHI TIẾT THUÊ VÀ BIÊN NHẬN THU TIỀN')
dictionary('e) rental_allocations – Chi tiết thuê dụng cụ',[
 ('id: BIGINT','PK; tự sinh.'),('booking_id: BIGINT','FK → bookings(id); đơn có dòng thuê.'),
 ('equipment_type_id: BIGINT','FK → equipment_types(id); loại dụng cụ được thuê.'),
 ('equipment_name_snapshot:\nVARCHAR(100)','Tên dụng cụ tại thời điểm đặt.'),('quantity: INTEGER','Số lượng đặt; CHECK > 0.'),
 ('unit_price_snapshot: NUMERIC(12,2)','Giá thuê một dụng cụ cho một lượt; CHECK ≥ 0.'),
 ('line_total: NUMERIC(12,2)','Bằng quantity × unit_price_snapshot; CHECK ≥ 0.'),
 ('handed_over_quantity: INTEGER','Mặc định 0; khi giao đủ chuyển thành quantity.'),
 ('returned_quantity: INTEGER','Mặc định 0; khi trả đủ chuyển thành quantity.')])
para('UNIQUE(booking_id, equipment_type_id) bảo đảm mỗi loại có một dòng trong đơn. CHECK: 0 ≤ returned_quantity ≤ handed_over_quantity ≤ quantity; mỗi số đã giao/đã trả chỉ nhận 0 hoặc quantity trong phạm vi giao/trả một lần.',size=11.5)
dictionary('f) payment_records – Biên nhận thu tiền',[
 ('id: BIGINT','PK; tự sinh.'),('booking_id: BIGINT','FK → bookings(id), UQ; mỗi đơn có tối đa một biên nhận.'),
 ('amount: NUMERIC(12,2)','CHECK > 0; dịch vụ kiểm tra bằng total_amount của đơn.'),
 ('method: VARCHAR(10)','CHECK = CASH; tiền mặt trong phạm vi phiên bản đầu.'),
 ('collected_by: BIGINT','FK → users(id); người thu phải có role ADMIN.'),
 ('collected_at: TIMESTAMP','Thời điểm xác nhận thu tiền.')])

page(); heading('3.5. GIẢI THÍCH CÁC QUAN HỆ TRONG ERD')
table(['Quan hệ / bội số','Khóa ngoại và ý nghĩa'],[
 ('users → bookings\n1 — 0..*','bookings.customer_id → users.id. Một khách có thể chưa có hoặc có nhiều đơn; mỗi đơn thuộc đúng một khách.'),
 ('courts → bookings\n1 — 0..*','bookings.court_id → courts.id. Một sân xuất hiện trong nhiều đơn ở các thời điểm khác nhau; mỗi đơn chỉ đặt một sân.'),
 ('courts → court_closures\n1 — 0..*','court_closures.court_id → courts.id. Một sân có nhiều khoảng đóng; mỗi khoảng chỉ áp dụng cho một sân.'),
 ('users → court_closures\n1 — 0..*','court_closures.created_by → users.id. Một quản trị viên tạo nhiều lịch đóng; mỗi lịch ghi một người tạo.'),
 ('bookings → rental_allocations\n1 — 0..*','rental_allocations.booking_id → bookings.id. Đơn có thể không thuê dụng cụ hoặc có nhiều dòng thuê.'),
 ('equipment_types → rental_allocations\n1 — 0..*','rental_allocations.equipment_type_id → equipment_types.id. Một loại dụng cụ có thể được thuê trong nhiều đơn.'),
 ('bookings → payment_records\n1 — 0..1','payment_records.booking_id → bookings.id, có UNIQUE. Đơn chưa thu tiền không có biên nhận; đã thu tiền có một biên nhận.'),
 ('users → payment_records\n1 — 0..*','payment_records.collected_by → users.id. Một quản trị viên có thể xác nhận thu nhiều đơn; mỗi biên nhận ghi một người thu.')],[6.1,10.7],11.5)
sub('Quan hệ nhiều–nhiều và lưu lịch sử')
para('Booking và EquipmentType có quan hệ nhiều–nhiều, được tách bằng RentalAllocation để lưu số lượng, giá và việc giao/trả. Cặp khóa ngoại của dòng thuê phải duy nhất; vẫn dùng id riêng làm khóa chính cho thuận tiện khi truy cập.')
para('Không xóa cứng tài khoản, sân hoặc loại dụng cụ đã được tham chiếu; dùng active = FALSE và khóa ngoại ON DELETE RESTRICT/NO ACTION. Đơn được hủy bằng trạng thái CANCELLED thay vì xóa, để giữ lịch sử và chứng từ.')

page(); heading('4. RÀNG BUỘC NGHIỆP VỤ VÀ KIỂM TRA THIẾT KẾ')
sub('4.1. Lịch sân và tồn dụng cụ')
para('Các khoảng thời gian là [bắt đầu, kết thúc). Hai khoảng giao nhau khi A.starts_at < B.ends_at và B.starts_at < A.ends_at. Do đó đơn 17:00–18:00 không trùng với đơn 18:00–19:00. Chỉ đơn CONFIRMED hoặc IN_USE giữ chỗ sân; đơn mới phải đúng giờ mở cửa và không nằm trong quá khứ.')
para('Khi tạo đơn, khóa bản ghi sân và các loại dụng cụ liên quan trong cùng giao dịch, kiểm tra lại lịch/tồn rồi mới lưu. Tạo lịch đóng cũng khóa cùng bản ghi sân. Quy trình dùng chung khóa bảo đảm hai yêu cầu đồng thời không cùng chiếm một khung giờ hoặc vượt số dụng cụ.')
para('Với từng loại dụng cụ, cộng số đặt của các đơn CONFIRMED giao khoảng giờ cần kiểm tra và số đã giao chưa trả của các đơn IN_USE, kể cả quá giờ. Không tính trùng một dòng ở cả hai nhóm. Tồn khả dụng = tổng số lượng − số đang giữ; chỉ nhận đặt khi đủ số lượng.')
sub('4.2. Trạng thái và thu tiền')
table(['Thao tác','Điều kiện / kết quả'],[
 ('Tạo đơn','CONFIRMED ngay khi đặt hợp lệ; chưa thu tiền và chưa giao dụng cụ.'),
 ('Hủy đơn','CONFIRMED → CANCELLED. Khách chỉ được hủy trước giờ bắt đầu ít nhất 60 phút; chưa thu tiền, chưa giao dụng cụ.'),
 ('Nhận khách','CONFIRMED → IN_USE. Thực hiện tại giờ bắt đầu hoặc trong thời gian đặt; giao đủ từng dòng thuê.'),
 ('Thu tiền','Chỉ ADMIN xác nhận, một lần, đủ total_amount; không cho thu ở đơn đã hủy. Chặn biên nhận thứ hai bằng UNIQUE.'),
 ('Hoàn tất','IN_USE → COMPLETED khi đã trả đủ dụng cụ và đã có biên nhận thu đủ tiền; đơn không thuê dụng cụ chỉ cần kiểm tra thu tiền.')],[3.5,13.3],11.5)
para('PK/FK/UQ và CHECK kiểm tra tính hợp lệ trong một hàng hoặc tính tham chiếu. Các điều kiện như vai trò người thu, số tiền bằng tổng đơn, tồn kho theo giờ và không trùng lịch cần kiểm tra nghiệp vụ trong giao dịch; không thể chỉ dựa vào khóa ngoại.',size=12)

page(); heading('4.3. VÍ DỤ ĐỐI CHIẾU MÔ HÌNH')
para('Ví dụ minh họa: khách đặt sân C01 từ 18:00 đến 19:00, tiền sân 120.000 đồng; thuê 2 vợt với đơn giá 15.000 đồng/vợt/lượt. Các con số chỉ là dữ liệu minh họa cho thiết kế.')
table(['Bước','Dữ liệu và kết quả mong đợi'],[
 ('1. Tạo đơn','bookings ghi khách, sân và khung giờ; status = CONFIRMED; court_price_snapshot = 120.000.'),
 ('2. Ghi dòng thuê','rental_allocations ghi quantity = 2; unit_price_snapshot = 15.000; line_total = 30.000; hai cột giao/trả bằng 0.'),
 ('3. Tính tổng','rental_subtotal = 30.000; total_amount = 150.000 đồng. Mỗi lượt sân dài đúng 1 giờ nên tiền sân bằng giá một giờ đã chốt.'),
 ('4. Nhận khách','Đơn chuyển IN_USE, ghi checked_in_at; handed_over_quantity = 2 và returned_quantity = 0.'),
 ('5. Trả và thanh toán','returned_quantity = 2; thêm một payment_record với amount = 150.000, method = CASH, collected_by là quản trị viên.'),
 ('6. Hoàn tất','Đơn chuyển COMPLETED và ghi completed_at sau khi kiểm tra đủ dụng cụ và đủ tiền.')],[3.5,13.3],12)
sub('Các tình huống kiểm tra nhất quán')
para('Một yêu cầu khác đặt cùng sân 18:00–19:00 phải bị từ chối, nhưng 19:00–20:00 có thể hợp lệ. Nếu chỉ còn một vợt khả dụng thì yêu cầu thuê hai vợt phải bị từ chối toàn bộ. Gửi lại cùng request_key và cùng nội dung phải trả đơn cũ, không tạo thêm dòng thuê.')
para('Không thể ghi hai biên nhận cho cùng đơn; không thể trả ba vợt khi mới giao hai; không thể hoàn tất khi dụng cụ chưa trả đủ hoặc chưa thu tiền. Thay đổi giá sân/giá thuê sau khi đặt không làm thay đổi các giá snapshot và tổng tiền của đơn cũ.')
sub('Kết luận')
para('Mô hình gồm 7 lớp thực thể tương ứng 7 bảng, thể hiện đầy đủ quy trình đặt sân, thuê dụng cụ và thu tiền tại quầy. Thiết kế phân tách rõ dữ liệu danh mục, đơn đặt, chi tiết thuê và biên nhận; các khóa và ràng buộc giúp bảo đảm tính nhất quán khi triển khai.')
sub('Tài liệu làm cơ sở')
para('1. Đăng ký đề tài SportHub – Nguyễn Đức Anh – K24DTCN115.docx.\n2. DE_XUAT_DU_AN.md, bản đề xuất và bàn giao cập nhật ngày 27/10/2026.\n3. Yêu cầu BT2 “Biểu đồ lớp (Class Diagram) và Lược đồ CSDL (ERD)” do sinh viên cung cấp.',size=11.5)

doc.core_properties.title='BT2 – Biểu đồ lớp và ERD SportHub'
doc.core_properties.subject='Kỹ thuật lập trình hướng đối tượng'
doc.core_properties.author='Nguyễn Đức Anh – K24DTCN115'
doc.core_properties.comments=''
doc.save(OUTPUT)
assert hashlib.sha256(SOURCE.read_bytes()).hexdigest()==SOURCE_HASH
print(json.dumps({'output':str(OUTPUT),'source_unchanged':True,'tables':len(doc.tables),'sections':len(doc.sections),'pictures':len(doc.inline_shapes)},ensure_ascii=False))

