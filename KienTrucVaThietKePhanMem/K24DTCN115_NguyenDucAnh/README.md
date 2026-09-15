# BÁO CÁO GIỮA KỲ - KIẾN TRÚC VÀ THIẾT KẾ PHẦN MỀM

**Sinh viên:** Nguyễn Đức Anh  
**Mã sinh viên:** K24DTCN115  
**Đề tài:** Hệ thống quản lý bán trái cây

## 1. Phân tích và thiết kế

Hệ thống được chia thành ba tầng:

- **Presentation:** tiếp nhận yêu cầu, gọi service và trả kết quả. Controller không truy cập dữ liệu trực tiếp.
- **Business Logic:** chứa quy tắc nghiệp vụ như số lượng yêu cầu phải lớn hơn 0 và không được vượt quá tồn kho.
- **Data Access:** cài đặt Repository và làm việc với `DBConnection`. Dữ liệu được lưu trong `List<Product>` đã có sẵn một số trái cây mặc định.

## 2. Triển khai mã nguồn

Phần chạy minh họa dùng Java với các package ngắn gọn: `controller`, `service`, `data`, `model` và `di`; `Main` nằm ở package mặc định. Entity `Product` biểu diễn sản phẩm. `DBConnection` khởi tạo sẵn danh sách xoài, cam và thanh long. `ProductRepository` là interface của tầng truy cập dữ liệu; `ProductRepositoryImpl` thao tác với danh sách này. `ProductService` là interface nghiệp vụ; `ProductServiceImpl` kiểm tra dữ liệu và số lượng tồn kho trước khi trừ kho.

Các dependency được truyền qua constructor. `Main` là composition root, nơi đăng ký interface với implementation và tạo scope chạy ứng dụng.

## 3. Giải trình Dependency Injection Lifetime

- **DBConnection - Scoped:** một kết nối dữ liệu được dùng chung trong một phiên xử lý để các repository nhìn thấy cùng một danh sách sản phẩm. Không chọn Singleton vì dữ liệu sẽ bị giữ và chia sẻ quá lâu giữa nhiều phiên; không chọn Transient vì mỗi lần resolve sẽ tạo lại danh sách mặc định.
- **ProductRepository/ProductRepositoryImpl - Scoped:** repository dùng cùng `DBConnection` trong scope, nhờ đó các lần đọc và cập nhật tồn kho sử dụng cùng một danh sách sản phẩm.
- **ProductService/ProductServiceImpl - Transient:** service không giữ trạng thái và nhẹ, vì vậy mỗi lần resolve có thể tạo một instance mới. Dependency Scoped bên trong vẫn thuộc scope hiện tại.
- **ProductController - Transient:** controller nhẹ, không giữ trạng thái giữa các lần sử dụng và chỉ điều phối request tới service.

`Singleton` được DI container hỗ trợ nhưng không dùng cho các thành phần trên, vì Singleton giữ trạng thái dữ liệu lâu hơn phạm vi xử lý và có thể gây lỗi khi nhiều luồng cùng cập nhật.
