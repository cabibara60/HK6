# Sổ tay tự trình diễn Lịch Xưởng

## Mục tiêu

Sáng Chủ nhật 27/12/2026, một người trình diễn cả bốn vai trò. Sau khi tập, người trình bày cần biết mình đang dùng tài khoản nào, lịch hẹn đang ở bước nào, thao tác tiếp theo là gì và vì sao hệ thống cho phép hoặc từ chối thao tác đó.

## Lựa chọn cách học

Kịch bản thao tác dễ tra khi trình chiếu nhưng thiếu phần giải thích. Tài liệu kỹ thuật giúp trả lời câu hỏi nhưng khó dò khi chuyển vai. Người trình bày chọn kết hợp cả hai. Đề xuất dùng một tệp `3.KienTrucVaThietKePhanMem/CuoiKi/SoTayDemo_LichXuong.html` mở ngoại tuyến, có phần giải thích thu gọn ngay dưới từng bước. Ứng dụng thật chạy riêng.

## Kịch bản đề xuất

Chuẩn bị bốn hồ sơ trình duyệt độc lập để chuyển vai mà vẫn giữ phiên đăng nhập. Ghi riêng mã của hai lịch hẹn.

| Lịch | Chuẩn bị và thao tác | Điểm cần giải thích |
| --- | --- | --- |
| A, ngày hôm sau | Khách đặt lịch. Lễ tân xác nhận và phân công. Khách đổi giờ, kiểm tra lại rồi hủy kèm lý do. | Khi đổi giờ thành công, lịch trở về Chờ xác nhận và bỏ phân công cũ. Hủy lịch giải phóng các ô giữ chỗ. |
| B, sáng trình diễn | Đặt trước một khung còn trống bao trùm giờ trình diễn. Lễ tân xác nhận, phân công và tiếp nhận xe. Kỹ thuật viên bắt đầu sửa, ghi kết quả. Lễ tân bàn giao. | Chỉ kỹ thuật viên được giao mới bắt đầu sửa được, từ giờ bắt đầu đến trước giờ kết thúc. |
| Quản trị | Mở Thống kê, lọc đúng ngày của lịch B và đối chiếu trạng thái. | Giá trị dịch vụ dự kiến khác với số tiền đã thu. |

Nếu lệch giờ, dùng lịch A để tiếp tục trình diễn. Dùng ca kiểm thử có đồng hồ cố định để giải thích quyền bắt đầu sửa, rồi trình bày các bước còn lại qua sơ đồ trạng thái.

## Cách dùng sổ tay

- Khi tập, mở từng bước để xem màn hình, tên nút, kết quả mong đợi, lời nói mẫu và cách xử lý lỗi. Khi trình chiếu, thu gọn về danh sách thao tác và vai trò.
- Ví dụ ở bước nhận xe, lễ tân chọn **Tiếp nhận xe** rồi **Xác nhận cập nhật**. Khi thấy **Đã tiếp nhận**, chuyển sang đúng kỹ thuật viên và mở **Công việc của tôi**.
- Phần ôn tập nối thao tác với API, lớp Java, bảng dữ liệu và câu hỏi phản biện về giao dịch, đặt trùng, phiên bản, giá dịch vụ và mẫu thiết kế. Các nhánh từ chối, khách không đến, gia hạn và quản lý danh mục có mục tra cứu riêng.

Sổ tay chỉ đề cập đến Lịch Xưởng, không chứa mật khẩu và không ghi dữ liệu vào ứng dụng. Giữ nguyên báo cáo cuối kỳ và mã nguồn. Khi kiểm tra bản HTML, mở thử ngoại tuyến, đối chiếu tên nút với giao diện và kiểm tra cả trường hợp chưa đến giờ sửa.
