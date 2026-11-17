from pathlib import Path
from docx import Document
from docx.shared import Cm,Pt,RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT,WD_CELL_VERTICAL_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from PIL import Image
import os,sys
w=Path(__file__).resolve().parent; figs=Path(sys.argv[1]) if len(sys.argv)>1 else w
out=Path('2026-11-17');out.mkdir(exist_ok=True);d=Document()
s=d.sections[0];s.page_height=Cm(29.7);s.page_width=Cm(21)
s.header_distance=s.footer_distance=Cm(1.25)
s.left_margin=s.right_margin=s.top_margin=s.bottom_margin=Cm(2.54)
for nm,size in [('Normal',13),('Heading 1',15),('Heading 2',13)]:
 st=d.styles[nm];st.font.name='Times New Roman';st.font.size=Pt(size);st.font.color.rgb=RGBColor(0,0,0)
 rr=st.element.get_or_add_rPr();rf=rr.find(qn('w:rFonts'))
 for k in ['asciiTheme','hAnsiTheme','eastAsiaTheme','cstheme']:rf.attrib.pop(qn('w:'+k),None)
 for k in ['ascii','hAnsi','eastAsia','cs']:rf.set(qn('w:'+k),'Times New Roman')
 st.paragraph_format.space_after=Pt(4);st.paragraph_format.space_before=Pt(0 if nm=='Normal' else 5)
 st.paragraph_format.line_spacing=1.5
def para(t='', bold=False):
 p=d.add_paragraph();p.add_run(t).bold=bold;return p
def short(t):
 p=para(t);p.paragraph_format.space_after=Pt(0);p.paragraph_format.line_spacing=1.15;return p
def heading(t,n=1):return d.add_heading(t,n)
def nextpage(title):
 p=heading(title);p.paragraph_format.page_break_before=True;return p
def fig(name,caption,maxh):
 path=next(p for p in [w/name,figs/name] if p.exists())
 with Image.open(path) as im: ratio=im.width/im.height
 p=d.add_paragraph();p.alignment=1;p.paragraph_format.line_spacing=1;p.paragraph_format.space_after=Pt(0);p.paragraph_format.keep_with_next=True
 p.add_run().add_picture(str(path),width=Cm(min(15.87,maxh*ratio)))
 p=para(caption);p.alignment=1;p.paragraph_format.line_spacing=1.05
 p.runs[0].italic=True;p.runs[0].font.size=Pt(11)
def tab(rows,widths,sz=11.5):
 t=d.add_table(rows=0,cols=len(widths));t.style='Table Grid';t.alignment=WD_TABLE_ALIGNMENT.CENTER;t.autofit=False
 for col,v in zip(t.columns,widths):col.width=Cm(v)
 for i,row in enumerate(rows):
  r=t.add_row();rp=r._tr.get_or_add_trPr();rp.append(OxmlElement('w:cantSplit'))
  for j,(cell,v,txt) in enumerate(zip(r.cells,widths,row)):
   cell.width=Cm(v);cell.vertical_alignment=WD_CELL_VERTICAL_ALIGNMENT.CENTER
   p=cell.paragraphs[0];p.paragraph_format.space_after=Pt(3);p.paragraph_format.space_before=Pt(3);p.paragraph_format.line_spacing=1.12
   run=p.add_run(txt);run.bold=i==0;run.font.size=Pt(sz)
   if i==0:
    sh=OxmlElement('w:shd');sh.set(qn('w:fill'),'EAEAEA');cell._tc.get_or_add_tcPr().append(sh);p.alignment=1
  if i==0:rp.append(OxmlElement('w:tblHeader'))
 return t
footer=s.footer.paragraphs[0];footer.alignment=1
fld=OxmlElement('w:fldSimple');fld.set(qn('w:instr'),'PAGE');footer._p.append(fld)
title=para('KIỂM TRA: PHÂN TÍCH THIẾT KẾ VÀ ĐẢM BẢO\nCHẤT LƯỢNG PHẦN MỀM',True);title.alignment=1;title.paragraph_format.line_spacing=1.15
short('Mã SV: K24DTCN115');short('Họ tên: Nguyễn Đức Anh');short('Nhóm: N02')
short('Đề tài: Ứng dụng quản lý tour du lịch')
heading('Câu 1. Biểu đồ use case và giải thích')
heading('a) Use case tổng quát',2)
fig('uc.png','Hình 1. Hai tác nhân và các chức năng của hệ thống quản lý tour.',10.5)
heading('b) Hai cách đăng ký cùng một chuyến',2)
para('Khách hàng xem danh sách, chọn một chuyến khởi hành và tự đặt chỗ qua web. Nếu khách đăng ký trực tiếp, nhân viên nhập thông tin thay khách. Người thao tác khác nhau nhưng số chỗ của hai kênh được trừ vào cùng một chuyến.')
para('Chỉ nhân viên được sửa thông tin tour. Xem danh sách không làm thay đổi giá, lịch khởi hành hay số chỗ còn lại.')
nextpage('Câu 1 (tiếp). Chi tiết các chức năng')
fig('catalog.png','Hình 2. Xem danh sách và cập nhật tour.',6.5)
para('Khi khách hoặc nhân viên mở danh sách, hệ thống tra cứu các tour để hiển thị tên tour, ngày đi, giá và tình trạng nhận khách. Khi sửa tour, nhân viên chọn bản ghi, thay đổi thông tin rồi lưu. Nếu giá âm hoặc thiếu ngày khởi hành, hệ thống báo lỗi và giữ nguyên bản ghi cũ.')
fig('detail.png','Hình 3. Đặt tour qua web và đăng ký trực tiếp cho khách.',8.2)
para('Các mũi tên «include» hướng đến phần việc bắt buộc của ca sử dụng. Muốn ghi nhận một lượt đăng ký, hệ thống phải kiểm tra thông tin khách, tình trạng nhận đăng ký và số chỗ của chuyến. Khách chỉ nhận mã đặt tour khi phiếu đã được lưu.')
nextpage('Câu 2. Biểu đồ trình tự thiết kế chức năng đặt tour')
heading('a) Trình tự xử lý yêu cầu',2)
seq=['seq.png'] if (figs/'seq.png').exists() else ['seq1.png','seq2.png']
fig(seq[0],'Hình 4. Trình tự xử lý khi khách gửi yêu cầu đặt tour.',16.5)
heading('b) Kịch bản chính',2)
para('Ví dụ, khách chọn hai chỗ cho chuyến Đà Lạt còn ba chỗ, nhập họ tên và số điện thoại rồi nhấn Đặt tour. Máy chủ kiểm tra dữ liệu và đọc số chỗ hiện tại của chuyến. Nếu chuyến còn mở và đủ chỗ, hệ thống lưu một phiếu cho hai người và giảm số chỗ từ ba xuống một trong cùng giao dịch. Sau khi lưu thành công, web hiển thị mã phiếu.')
if len(seq)>1:
 nextpage('Câu 2 (tiếp). Các trường hợp ngoại lệ')
 fig(seq[1],'Hình 5. Các nhánh từ chối và hoàn tác khi đặt tour.',15.9)
else: 
 nextpage('Câu 2 (tiếp). Các trường hợp ngoại lệ')
tab([['Trường hợp','Phản hồi và trạng thái sau xử lý'],
 ['Dữ liệu không hợp lệ','Thiếu họ tên, số liên hệ sai hoặc số khách không phải số nguyên dương: chỉ ra trường cần sửa; không tạo phiếu.'],
 ['Chuyến đã đóng','Dù web còn hiển thị chỗ trống, máy chủ từ chối yêu cầu và đề nghị chọn chuyến khác.'],
 ['Số chỗ không đủ','Báo số chỗ hiện còn để khách giảm số người hoặc đổi chuyến. Không ghi nhận một phần yêu cầu.'],
 ['Ghi dữ liệu thất bại','Hoàn tác phần đã ghi, giữ nguyên số chỗ và báo chưa đặt thành công. Không trả mã xác nhận.']], [4.0,11.9])

nextpage('Câu 3. Checklist web cho chức năng đặt tour du lịch')
para('Chuẩn bị một chuyến còn mở, một chuyến đã đóng và hai phiên trình duyệt độc lập. Sau mỗi lần gửi, đối chiếu thông báo trên web với phiếu và số chỗ thực tế của chuyến. Cột cuối dành cho người chạy kiểm thử.')
tab([['Mã','Thao tác cần kiểm tra','Kết quả mong đợi','Đạt/\nLỗi'],
['CK01','Mở form từ chuyến đã chọn.','Tên tour và ngày đi khớp với chuyến vừa chọn.',''],
['CK02','Bỏ trống họ tên hoặc chỉ nhập khoảng trắng.','Báo lỗi tại ô họ tên; không tạo phiếu.',''],
['CK03','Nhập chữ vào số điện thoại rồi sửa thành số hợp lệ.','Chỉ rõ lỗi; cho sửa mà vẫn giữ các trường đúng.',''],
['CK04','Lần lượt nhập số khách là 0, −1, 1,5 và để trống.','Từ chối từng giá trị; yêu cầu số nguyên dương.',''],
['CK05','Đặt đúng số chỗ còn lại.','Có mã phiếu, số khách đúng; số chỗ còn lại bằng 0.',''],
['CK06','Chọn 4 khách khi chỉ còn 3 chỗ.','Báo không đủ chỗ; vẫn còn 3 chỗ, không có phiếu mới.',''],
['CK07','Mở form rồi cho nhân viên đóng chuyến trước lúc gửi.','Báo chuyến đã đóng dù trang cũ còn hiển thị chỗ.',''],
['CK08','Hai phiên cùng đặt chỗ cuối của một chuyến.','Chỉ một phiên nhận mã; phiên kia được báo hết chỗ.',''],
['CK09','Nhấn nút Đặt tour hai lần liên tiếp cho cùng yêu cầu.','Chỉ sinh một phiếu và chỉ trừ chỗ một lần.',''],
['CK10','Mô phỏng lỗi lưu phiếu trên môi trường thử.','Web báo thất bại; không còn phiếu dở, số chỗ không đổi.',''],
['CK11','Dùng bàn phím và màn hình điện thoại để gửi form.','Đọc được nhãn, đến được nút Đặt tour và thấy thông báo kết quả.',''],
['CK12','Gửi yêu cầu có số khách âm trực tiếp tới máy chủ.','Máy chủ từ chối dù đã bỏ qua kiểm tra ở trình duyệt.','']
],[1.8,5.55,7.05,1.5],11.5)
nextpage('Câu 4. Xác định test case bằng bảng quyết định')
heading('a) Điều kiện và hành động',2)
para('Mỗi cột là một quy tắc. Đ = đúng, S = sai, dấu “–” là điều kiện không cần xét vì đã có kết quả ở bước trước. Dòng “ghi giao dịch thành công” chỉ xét khi dữ liệu hợp lệ, chuyến mở và còn đủ chỗ.')
tab([['Điều kiện / hành động','R1','R2','R3','R4','R5'],
['Dữ liệu khách và số người hợp lệ?','S','Đ','Đ','Đ','Đ'],
['Chuyến còn nhận đăng ký?','–','S','Đ','Đ','Đ'],
['Số chỗ còn ≥ số người đặt?','–','–','S','Đ','Đ'],
['Ghi giao dịch thành công?','–','–','–','S','Đ'],
['Báo lỗi dữ liệu nhập','×','','','',''],
['Báo chuyến đã đóng','','×','','',''],
['Báo không đủ chỗ','','','×','',''],
['Hoàn tác và báo lỗi lưu','','','','×',''],
['Xác nhận đặt thành công, trả mã phiếu','','','','','×']], [8.6,1.45,1.45,1.45,1.45,1.45])
heading('b) Test case tương ứng',2)
para('Chạy độc lập từng ca, đặt lại chuyến về 3 chỗ trước mỗi lần thử. Trừ khi ghi khác, chuyến đang mở, họ tên là Nguyễn An, số điện thoại là 0901234567 và kho dữ liệu hoạt động bình thường.')
tab([['Ca / quy tắc','Dữ liệu và thao tác','Kết quả mong đợi'],
['TC01 / R1','Để trống họ tên, đặt 2 chỗ.','Báo thiếu họ tên; không có phiếu, còn 3 chỗ.'],
['TC02 / R2','Đóng chuyến rồi gửi yêu cầu 2 chỗ.','Báo đã ngừng nhận khách; không có phiếu, còn 3 chỗ.'],
['TC03 / R3','Gửi yêu cầu đặt 4 chỗ.','Báo chỉ còn 3 chỗ; không tạo phiếu.'],
['TC04 / R4','Đặt 2 chỗ, gây lỗi ghi phiếu trước khi hoàn tất giao dịch.','Báo chưa đặt thành công; không trả mã, còn đủ 3 chỗ sau hoàn tác.'],
['TC05 / R5','Gửi yêu cầu đặt đúng 3 chỗ.','Nhận một mã phiếu cho 3 người; chuyến còn 0 chỗ.']], [2.5,6.0,7.4],11.5)
d.core_properties.author='Nguyễn Đức Anh';d.core_properties.title='Kiểm tra – Ứng dụng quản lý tour du lịch'
d.save(out/'N02 Nguyễn Đức Anh.docx')


