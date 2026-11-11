# Trang web xem phim — bản demo bài tập

Nguyễn Đức Anh · K24DTCN115. Theo `N02 Nguyễn Đức Anh - K24DTCN115.docx`.

## Chạy nhanh

Cài và mở **Docker Desktop**, sau đó mở terminal tại thư mục này:

```powershell
docker compose up -d --build
```

Mở **http://localhost:8088**. Lần đầu cần mạng để tải image/dependency; các lần sau video và danh mục chạy tại máy.

```powershell
docker compose down          # Dừng, giữ dữ liệu
docker compose logs backend  # Xem lỗi backend nếu có
```

## Có gì trong demo?

- **Tìm kiếm phim:** tên, thể loại, năm; kết hợp bộ lọc; 6 phim/trang.
- Nhập tên phim ở thanh tìm kiếm trên header; bộ lọc bên dưới chỉ gồm thể loại và năm. Hai nơi dùng chung điều kiện tìm kiếm; xóa bộ lọc hoặc về trang chủ sẽ xóa từ khóa trên header.
- Trang chủ dùng logo và bố cục banner phim nổi bật theo repo giao diện tham khảo; nút phát mở cùng trang xem phim như thẻ phim trong danh mục.
- **Xem phim:** phát, tạm dừng, tua, âm lượng, toàn màn hình; lưu trạng thái phiên xem.
- 8 phim hư cấu hiển thị, **chung một video tự tạo dài 30 giây**. Có thêm một phim ẩn và một thể loại ẩn để kiểm tra BR01.
- Không có tài khoản, yêu thích, thanh toán hoặc quản trị.

## Công nghệ và cấu trúc

```text
frontend/  React + TypeScript + Vite, HTML5 video
backend/   Java 21 + Spring Boot + Spring Data JPA
compose.yml PostgreSQL 17 + backend + Nginx
docs/DOI_CHIEU_WORD.md  Bảng đối chiếu tài liệu và code
reference/             Component gốc dùng tham khảo, không đưa vào build
```

Ba entity: `Movie`, `Genre`, `PlaybackSession`. `movie_genre` chỉ là bảng nối nhiều–nhiều.

Thông tin PostgreSQL cục bộ: `localhost:5433`, database/user `movie_demo`, mật khẩu mặc định `movie_demo_local`. Đây là cấu hình demo tại máy; có thể đặt `DB_PASSWORD` qua file `.env` trước khi tạo dữ liệu lần đầu. Không đưa `.env` lên Git.

## Chạy để sửa code

Yêu cầu Java 21, Maven 3.6.3+, Node 22.12+ hoặc Node 24.

```powershell
docker compose up -d db
cd backend
mvn spring-boot:run
```

Mở terminal thứ hai tại thư mục project:

```powershell
cd frontend
npm ci
npm run dev
```

Mở `http://localhost:5173`. Vite chuyển `/api` sang backend cổng `8080`. Khi chạy Docker hoàn chỉnh, Nginx phục vụ FE và video, chuyển `/api` đến backend; không có CORS cấu hình rộng.

## Dữ liệu và nguồn

Schema và dữ liệu mẫu ở `backend/src/main/resources/schema.sql`, `data.sql`. Khởi động lại không xóa phiên xem. Video nằm tại `frontend/public/media/demo.mp4`; không cần chạy script tạo tài nguyên để sử dụng demo.

Header và cách trình bày được điều chỉnh từ [truong210120/rophim](https://github.com/truong210120/rophim). Phần tìm kiếm và xem phim nối API Java được triển khai trong project này. Không tích hợp nguồn phim hoặc tài khoản từ repo mẫu. Chi tiết nguồn ở [THIRD_PARTY.md](THIRD_PARTY.md).
