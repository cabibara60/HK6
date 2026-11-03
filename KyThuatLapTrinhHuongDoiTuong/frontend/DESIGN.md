# SportHub UI

Mục đích: thao tác đặt sân và vận hành quầy, không phải landing page quảng cáo.

- Nền trắng ngà #f7f8f3, chữ xanh đậm #243e34, nút chính #194c3e; xanh nhạt để chỉ vùng lựa chọn.
- Be Vietnam Pro với fallback system-ui. Font từ Google Fonts; nếu offline dùng font hệ thống.
- Hình học sân cầu lông bằng CSS; không dùng ảnh stock hoặc dữ liệu chứng thực giả.
- Trang đặt sân: chọn sân/ngày → chọn slot → thuê dụng cụ/tổng tạm tính. Desktop có cột tóm tắt; mobile xếp dọc.
- Quản trị dùng bảng và form đơn giản; thông tin tiền thực thu khác tiền đơn chưa thu.
- Label gắn input; trạng thái loading/error/empty; focus rõ; nút tối thiểu 44px; tôn trọng prefers-reduced-motion.
- Browser chưa khả dụng trong môi trường kiểm chứng. Các quyết định responsive là code đã viết, chưa phải kết quả visual QA.
