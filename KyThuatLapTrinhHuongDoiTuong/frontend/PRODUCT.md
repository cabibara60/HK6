# SportHub frontend

<!-- impeccable:product-schema 1 -->

## Platform
web

## Stack
React + TypeScript + Vite. Backend Spring Boot/JPA/Gradle; API cùng origin khi đóng gói.

## Users
CUSTOMER đặt sân/thuê dụng cụ và theo dõi đơn. ADMIN vận hành sân, giao/trả dụng cụ, thu CASH và quản lý danh mục.

## Product Purpose
Bài cá nhân; ưu tiên các hành trình hoạt động và code đơn giản. Pattern chỉ có comment ngắn trong source; người dùng tự giải thích, không cần ghi chú SOLID.

## Constraints
Không cổng thanh toán trong bản đầu. Không đưa thông tin kỹ thuật triển khai vào luồng người dùng. Số tiền xác nhận do backend tính; UI hiển thị trạng thái và lỗi thật.

## Design assumptions
Giao diện tiếng Việt, dùng được trên desktop/mobile. Màu xanh sân cầu lông và nền sáng là lựa chọn triển khai của agent, chưa có phản hồi thẩm mỹ từ người dùng. Không có benchmark UX hoặc kết quả kiểm chứng trình duyệt.
