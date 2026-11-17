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
],[1.3,5.75,7.35,1.5],11.5)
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

