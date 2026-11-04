from pathlib import Path
import shutil

script = Path(__file__).with_name('build_report.py')
root = script.parents[2]
current = next(root.glob('BT2*.docx'))
backup = script.parent / 'ban-day-du-12-trang.docx'
if not backup.exists():
    shutil.copy2(current, backup)

# Reuse the established source formatting, diagrams, and table helpers only.
prefix = script.read_text(encoding='utf-8').split("para('BÀI TẬP 2',True")[0]
exec(compile(prefix, str(script), 'exec'), globals())

para('BÀI TẬP 2: BIỂU ĐỒ LỚP VÀ ERD', True, WD_ALIGN_PARAGRAPH.CENTER, 16)
para('Đề tài: SportHub – Đặt sân thể thao và thuê dụng cụ', True, WD_ALIGN_PARAGRAPH.CENTER, 14)
para('Họ và tên: Nguyễn Đức Anh                    MSV: K24DTCN115')
para('Môn học: Kỹ thuật lập trình hướng đối tượng')
para('SportHub hỗ trợ khách hàng đặt sân, thuê dụng cụ và thanh toán tiền mặt. Quản trị viên quản lý sân, lịch đóng sân, dụng cụ và xác nhận thu tiền.')

heading('1. Biểu đồ lớp')
para('Các lớp chính và ý nghĩa trong bài toán:')
table(['Lớp', 'Ý nghĩa'], [
    ('User', 'Lưu thông tin tài khoản, gồm khách hàng và quản trị viên.'),
    ('Court', 'Lưu thông tin sân, giá thuê theo giờ và trạng thái hoạt động.'),
    ('CourtClosure', 'Lưu khoảng thời gian sân tạm đóng và lý do đóng sân.'),
    ('Booking', 'Lưu đơn đặt sân: khách đặt, sân, thời gian, tổng tiền và trạng thái đơn.'),
    ('EquipmentType', 'Lưu loại dụng cụ, tổng số lượng và giá thuê.'),
    ('RentalAllocation', 'Lưu dụng cụ thuê trong một đơn, số lượng, giá thuê, số đã giao và đã trả.'),
    ('PaymentRecord', 'Lưu lần thu tiền của một đơn: số tiền, thời điểm và người thu.')
], [4.2, 12.6], 12)
para('Sơ đồ ở trang sau thể hiện thuộc tính, phương thức và quan hệ giữa các lớp. Các thuộc tính được đặt private; phương thức được đặt public để thực hiện thao tác nghiệp vụ.')
para('Chú thích: “−” là private; “+” là public. Bội số 1 là đúng một; 0..1 là không hoặc một; 0..* là không hoặc nhiều.', size=12)

orient(True)
heading('Sơ đồ lớp của SportHub')
p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run().add_picture(str(UML_IMAGE), width=Cm(25))
para('Các đường nối thể hiện quan hệ giữa các lớp; số ở hai đầu biểu thị bội số của quan hệ.', align=WD_ALIGN_PARAGRAPH.CENTER, size=11)

page()
heading('2. Lược đồ cơ sở dữ liệu (ERD)')
p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.add_run().add_picture(str(ERD_IMAGE), width=Cm(25))
para('PK: khóa chính; FK: khóa ngoại; UQ: duy nhất. equipment_type_id tham chiếu equipment_types.id.', align=WD_ALIGN_PARAGRAPH.CENTER, size=11)

orient(False)
heading('Giải thích các bảng và quan hệ')
table(['Bảng', 'Dữ liệu lưu trữ'], [
    ('users', 'Tài khoản và vai trò người dùng.'),
    ('courts', 'Thông tin sân và giá thuê sân.'),
    ('court_closures', 'Lịch đóng sân, sân bị đóng và người tạo lịch.'),
    ('bookings', 'Đơn đặt sân, khách đặt, khung giờ và tổng tiền.'),
    ('equipment_types', 'Danh mục dụng cụ, số lượng và giá thuê.'),
    ('rental_allocations', 'Các dòng thuê dụng cụ thuộc từng đơn đặt sân.'),
    ('payment_records', 'Biên nhận thu tiền của đơn đặt sân.')
], [5.0, 11.8], 12)
sub('Các quan hệ trong lược đồ')
table(['Quan hệ', 'Giải thích'], [
    ('users – bookings (1–n)', 'Một khách hàng có thể tạo nhiều đơn; mỗi đơn thuộc một khách hàng.'),
    ('courts – bookings (1–n)', 'Một sân có nhiều đơn ở các thời điểm khác nhau; mỗi đơn đặt một sân.'),
    ('courts – court_closures (1–n)', 'Một sân có thể có nhiều khoảng thời gian đóng sân.'),
    ('users – court_closures (1–n)', 'Một quản trị viên có thể tạo nhiều lịch đóng sân.'),
    ('bookings – rental_allocations (1–n)', 'Một đơn có thể có nhiều dòng thuê dụng cụ; cũng có thể không thuê.'),
    ('equipment_types – rental_allocations (1–n)', 'Một loại dụng cụ có thể xuất hiện trong nhiều dòng thuê.'),
    ('bookings – payment_records (1–0..1)', 'Mỗi đơn có tối đa một biên nhận; chưa thu tiền thì chưa có biên nhận.'),
    ('users – payment_records (1–n)', 'Một quản trị viên có thể xác nhận thu tiền cho nhiều đơn.')
], [7.1, 9.7], 11.5)
para('Lưu ý: Không đặt trùng giờ trên cùng một sân; số dụng cụ thuê không vượt số còn lại. Bảng rental_allocations liên kết đơn đặt sân với loại dụng cụ và lưu số lượng thuê.', size=12)

doc.core_properties.title = 'Bài tập 2 – Biểu đồ lớp và ERD SportHub'
doc.core_properties.subject = 'Bài tập môn Kỹ thuật lập trình hướng đối tượng'
doc.core_properties.author = 'Nguyễn Đức Anh – K24DTCN115'
doc.core_properties.comments = ''
doc.save(OUTPUT)
assert hashlib.sha256(SOURCE.read_bytes()).hexdigest() == SOURCE_HASH
(WORK / 'artifact.md').write_text('''# BT2 simplified exercise
Four-page target: class meanings; landscape class diagram; landscape ERD;
table meanings and all eight relationships. Times New Roman 13 pt body,
12 pt summary tables, original A4 margins. Retain seven domain classes.
Omit report introduction, full data dictionary, architecture discussion,
implementation validation scenarios, references, and conclusion.
Keep the original registration document unchanged. The former full report
is retained internally as ban-day-du-12-trang.docx. Update the existing
public BT2 file so the user receives one current deliverable.
''', encoding='utf-8')
print(json.dumps({'output': str(OUTPUT), 'tables': len(doc.tables),
                  'diagrams': len(doc.inline_shapes), 'source_unchanged': True}, ensure_ascii=False))
