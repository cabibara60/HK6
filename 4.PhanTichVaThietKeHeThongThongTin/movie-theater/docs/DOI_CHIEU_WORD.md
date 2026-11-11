# Đối chiếu với bản Word cuối

Nguồn: `N02 Nguyễn Đức Anh - K24DTCN115.docx`. Bản Word không bị sửa khi tạo project. Phạm vi: UC01 Tìm kiếm phim, UC02 Xem phim.

## Entity và dữ liệu

| Trong Word | Trong code | Ánh xạ |
|---|---|---|
| Movie | `domain/Movie.java` | `movies`: movieId, title, synopsis, releaseYear, durationSeconds, posterUrl, mediaUrl, status |
| Genre | `domain/Genre.java` | `genres`: genreId, name, description, status |
| Movie–Genre | `Movie.genres` | `@ManyToMany`, bảng nối `movie_genre` |
| PlaybackSession | `domain/PlaybackSession.java` | `playback_sessions`: sessionId, movie, ownerKeyHash, positionSeconds, status, startedAt, endedAt, lastEventSeq, version |
| Movie–PlaybackSession | `PlaybackSession.movie` | `@ManyToOne`, khóa ngoại movie_id |

Giữ `Movie.isAvailable()`, `Genre.isActive()`, `PlaybackSession.applyEvent()` và `isTerminal()`. Giá trị trạng thái giữ nguyên: AVAILABLE/UNAVAILABLE; ACTIVE/INACTIVE; CREATED/PLAYING/PAUSED/ENDED/FAILED. Các kiểu số dùng lớp bao khi phù hợp với JPA; ý nghĩa dữ liệu không đổi. `Genre.movies` là quan hệ hai chiều tùy chọn trong Word, bản demo chỉ cần chiều `Movie.genres`.

## Class thiết kế

| Class / thành phần trong Word | File hiện thực |
|---|---|
| SearchPage, WatchPage | `frontend/src/SearchPage.tsx`, `WatchPage.tsx` |
| MovieController | `web/MovieController.java`: search, genres |
| PlaybackController | `web/PlaybackController.java`: start, update, state |
| MovieSearchService | `service/MovieSearchService.java`: search, listActiveGenres |
| PlaybackService | `service/PlaybackService.java`: start, update, getState |
| MovieRepository | `repository/MovieRepository.java`, JpaSpecificationExecutor |
| GenreRepository | `repository/GenreRepository.java` |
| PlaybackSessionRepository | `repository/PlaybackSessionRepository.java` |
| Các DTO | Package `dto`: SearchRequest, GenreDto, MovieSummaryDto, MoviePageDto, PlaybackStartDto, PlaybackEventDto, PlaybackStateDto, ErrorDto |

Tên StateDto viết tắt trong sơ đồ được hiện thực thành PlaybackStateDto, như bảng DTO của báo cáo. Đường dẫn Java trong bảng tính từ `backend/src/main/java/vn/ptit/movie/`.

## API

| API | Chức năng |
|---|---|
| GET /api/genres | Danh sách Genre ACTIVE |
| GET /api/movies?keyword=&genreId=&year=&page=0&size=6 | Tìm kiếm, kết hợp AND, chỉ Movie AVAILABLE |
| POST /api/movies/{id}/playback | Tạo phiên CREATED, trả mã phiên, khóa và nguồn video; HTTP 201 |
| GET /api/playback/{id} | Đọc trạng thái; cần X-Playback-Key |
| PUT /api/playback/{id}/state | Cập nhật event, positionSeconds, eventSeq; cần X-Playback-Key |

## Quy tắc chính

- BR01: phim ẩn không xuất hiện và không được mở; bộ lọc chỉ dùng thể loại ACTIVE.
- BR02: bỏ khoảng trắng thừa, lọc AND, năm 1000–9999, size 1–50, trang từ 0. Ký tự `%`/`_` được tìm như ký tự thường, không trở thành wildcard.
- BR03: mỗi lượt mở tạo UUID và khóa ngẫu nhiên 32 byte. Chỉ lưu SHA-256 của khóa; trình duyệt giữ khóa trong bộ nhớ trang xem.
- BR04: vị trí nằm trong thời lượng. PLAY/PAUSE/SEEK/ENDED/ERROR cập nhật theo vòng đời; sự kiện cũ không làm lùi phiên. `@Version` kiểm soát cập nhật đồng thời.
- BR05: lỗi video chuyển FAILED. Thử lại hoặc xem lại tạo phiên mới.

## Những phần giản lược

- Nhiều bản ghi phim dùng chung đúng một MP4 30 giây; ảnh và tên phim đều là dữ liệu minh họa.
- React chạy với Vite để đơn giản hơn Next.js của repo giao diện mẫu. Các entity, class nghiệp vụ và API vẫn theo Word.
- Nginx đồng thời phục vụ FE và video tĩnh, hỗ trợ Range để tua; không dựng riêng một máy chủ media.
- HTTP trên localhost để trình diễn. HTTPS trong sơ đồ là phương án triển khai ra máy chủ, chưa cấu hình chứng chỉ cho bản chạy tại máy.
- Chưa có migration framework hoặc hệ thống quản trị dữ liệu. Các file SQL tạo dữ liệu ban đầu; thay cấu trúc sau này cần cập nhật schema phù hợp.
