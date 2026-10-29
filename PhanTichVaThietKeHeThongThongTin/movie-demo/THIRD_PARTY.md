# Nguồn giao diện và tài nguyên

- Repo được sử dụng: https://github.com/truong210120/rophim
- Component gốc: `src/component/Header.tsx`; CSS gốc: `src/app/globals.css`. Bản đã đọc được giữ ở `reference/` để đối chiếu. FE hiện tại điều chỉnh header cuộn trang, form tìm kiếm, nền tối và màu nhấn; bỏ Next navigation, auth, dropdown và các phụ thuộc ngoài phạm vi.
- Repo thứ hai được xem để so sánh: https://github.com/VoDaiLocz/rophim. Không nhập backend NestJS hoặc monorepo của repo này.
- Cập nhật 2026-10-28: sử dụng `public/logo.svg` của repo đầu tại `frontend/public/rophim-logo.svg`; đối chiếu bố cục banner tại `src/app/phimhay/page.tsx`. Các file nguồn đã đọc được lưu trong `reference/`. Banner demo lấy thông tin và poster từ API hiện có; không nhập danh mục phim thương mại, các mục đăng nhập, yêu thích hoặc bình luận của mẫu.
- Không thấy file LICENSE trong snapshot repo đầu đã tải; không gán cho mã gốc một giấy phép mới hoặc tuyên bố đây là mã do tác giả bài tập tự viết toàn bộ.
- Poster SVG và video MP4 do công cụ trong `tools/create-demo-assets.py` tạo cho bài tập; không chứa phim thương mại hoặc tài nguyên phim lấy từ hai repo.
- Script tạo tài nguyên cần Pillow, imageio-ffmpeg và font Arial trên Windows. Người sử dụng demo không cần các công cụ này vì file đã được tạo sẵn.

Tài liệu kỹ thuật: [Spring Boot](https://docs.spring.io/spring-boot/3.5/system-requirements.html), [React](https://react.dev/), [Vite](https://vite.dev/guide/), [PostgreSQL](https://www.postgresql.org/docs/17/), [HTML video](https://developer.mozilla.org/en-US/docs/Web/HTML/Element/video).
