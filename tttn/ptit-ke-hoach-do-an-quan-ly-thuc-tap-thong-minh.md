# Kế hoạch đồ án: Hệ thống quản lý thực tập và ứng tuyển thông minh cho sinh viên

## 1. Thông tin đề tài

**Tên đề tài đề xuất:**

> Xây dựng hệ thống quản lý thực tập và hỗ trợ ghép nối vị trí thực tập cho sinh viên

**Tên mở rộng nếu cần nhấn mạnh phần thông minh:**

> Xây dựng hệ thống quản lý thực tập và ứng tuyển thông minh dựa trên hồ sơ năng lực sinh viên

**Loại sản phẩm:** Web application

**Đối tượng sử dụng:**

- Sinh viên
- Doanh nghiệp
- Giảng viên hướng dẫn
- Quản trị viên

**Mục tiêu:** Xây dựng một hệ thống quản lý toàn bộ quy trình thực tập, từ đăng tin, ứng tuyển, ghép nối, theo dõi tiến độ đến đánh giá kết quả; đồng thời đề xuất vị trí phù hợp dựa trên hồ sơ năng lực của sinh viên.

---

## 2. Vấn đề cần giải quyết

Quy trình thực tập thường bị phân tán giữa biểu mẫu, email, bảng tính và các kênh liên lạc riêng. Sinh viên khó tìm vị trí phù hợp; doanh nghiệp mất thời gian sàng lọc; giảng viên khó theo dõi tiến độ; nhà trường thiếu dữ liệu tổng hợp.

Hệ thống cần giải quyết:

1. Quản lý tập trung hồ sơ sinh viên và doanh nghiệp.
2. Quản lý vị trí thực tập và quá trình ứng tuyển.
3. Hỗ trợ ghép nối sinh viên với vị trí phù hợp.
4. Theo dõi nhật ký, tiến độ và báo cáo thực tập.
5. Đánh giá sinh viên theo tiêu chí thống nhất.
6. Cung cấp dashboard và số liệu phục vụ quản lý.

---

## 3. Mục tiêu cụ thể

- Xây dựng hệ thống xác thực và phân quyền theo vai trò.
- Số hóa quy trình đăng tin, ứng tuyển, xét duyệt và tiếp nhận thực tập.
- Xây dựng hồ sơ năng lực gồm kỹ năng, học vấn, dự án, kinh nghiệm và CV.
- Xây dựng thuật toán xếp hạng mức độ phù hợp giữa sinh viên và vị trí.
- Theo dõi tiến độ qua nhật ký tuần, mốc công việc và cảnh báo trễ hạn.
- Hỗ trợ nộp báo cáo, nhận xét và chấm điểm đa phía.
- Trực quan hóa dữ liệu bằng dashboard.
- Triển khai hệ thống chạy thật bằng Docker.
- Đánh giá tính đúng đắn, hiệu năng và chất lượng gợi ý.

---

## 4. Phạm vi

### 4.1. Phạm vi bắt buộc

- Đăng ký, đăng nhập, refresh token, quên mật khẩu.
- Phân quyền `STUDENT`, `COMPANY`, `LECTURER`, `ADMIN`.
- Quản lý hồ sơ sinh viên.
- Quản lý hồ sơ doanh nghiệp.
- Quản lý vị trí thực tập.
- Tìm kiếm, lọc và lưu vị trí.
- Ứng tuyển và theo dõi trạng thái.
- Ghép nối sinh viên - vị trí theo điểm phù hợp.
- Phân công giảng viên hướng dẫn.
- Nhật ký thực tập theo tuần.
- Nộp và quản lý báo cáo.
- Nhận xét, đánh giá, tổng hợp điểm.
- Dashboard theo từng vai trò.
- Thông báo trong hệ thống và email cho sự kiện quan trọng.

### 4.2. Phần nâng cao

Chỉ làm sau khi phần bắt buộc ổn định:

- Đọc CV PDF để gợi ý kỹ năng cho hồ sơ.
- Phân tích kỹ năng còn thiếu so với vị trí mong muốn.
- Gợi ý vị trí cá nhân hóa dựa trên lịch sử xem và ứng tuyển.
- Xuất PDF/Excel báo cáo quản lý.
- Lịch phỏng vấn và nhắc hạn.
- Audit log cho thao tác quan trọng.

### 4.3. Ngoài phạm vi

- Mạng xã hội đầy đủ.
- Chat thời gian thực.
- Hệ thống tuyển dụng lao động quy mô lớn.
- Tự huấn luyện mô hình AI lớn.
- Thanh toán.
- Mobile app riêng.

---

## 5. Quy trình nghiệp vụ chính

### 5.1. Quy trình ứng tuyển

1. Doanh nghiệp đăng ký và gửi hồ sơ xác minh.
2. Admin duyệt doanh nghiệp.
3. Doanh nghiệp đăng vị trí thực tập.
4. Admin hoặc giảng viên duyệt tin.
5. Sinh viên hoàn thiện hồ sơ và CV.
6. Hệ thống tính điểm phù hợp cho từng vị trí.
7. Sinh viên ứng tuyển.
8. Doanh nghiệp xem hồ sơ, sắp lịch phỏng vấn và cập nhật kết quả.
9. Sinh viên xác nhận vị trí thực tập.
10. Giảng viên được phân công theo dõi.

### 5.2. Quy trình thực tập

1. Sinh viên bắt đầu kỳ thực tập.
2. Sinh viên nộp nhật ký theo tuần.
3. Doanh nghiệp hoặc giảng viên nhận xét.
4. Hệ thống cảnh báo khi thiếu nhật ký hoặc trễ mốc.
5. Sinh viên nộp báo cáo cuối kỳ.
6. Doanh nghiệp và giảng viên chấm theo rubric.
7. Hệ thống tổng hợp kết quả.

### 5.3. Trạng thái ứng tuyển

`SUBMITTED` → `SCREENING` → `INTERVIEW` → `ACCEPTED` hoặc `REJECTED`

Sau `ACCEPTED`, sinh viên có thể chuyển sang `CONFIRMED` hoặc `DECLINED`.

Mọi lần đổi trạng thái phải lưu người thực hiện, thời gian và ghi chú.

---

## 6. Module chức năng

### 6.1. Xác thực và phân quyền

- Đăng ký, đăng nhập, đăng xuất.
- Access token ngắn hạn và refresh token.
- Xác minh email, quên mật khẩu.
- Role-based access control.
- Khóa/mở tài khoản.

### 6.2. Hồ sơ sinh viên

- Thông tin cá nhân và học tập.
- GPA, chuyên ngành, địa điểm mong muốn.
- Kỹ năng và mức độ thành thạo.
- Ngoại ngữ, chứng chỉ.
- Dự án, kinh nghiệm.
- Upload và quản lý CV.
- Trạng thái sẵn sàng thực tập.

### 6.3. Doanh nghiệp

- Hồ sơ doanh nghiệp.
- Người đại diện.
- Trạng thái xác minh.
- Quản lý thành viên tuyển dụng.
- Thống kê tin và ứng viên.

### 6.4. Vị trí thực tập

- Tiêu đề, mô tả, quyền lợi.
- Kỹ năng bắt buộc và ưu tiên.
- Địa điểm, hình thức làm việc.
- Số lượng, hạn ứng tuyển.
- Trạng thái nháp, chờ duyệt, đang mở, đóng.
- Tìm kiếm, lọc, phân trang và sắp xếp.

### 6.5. Ứng tuyển

- Nộp CV và thư giới thiệu.
- Theo dõi trạng thái.
- Lịch sử xử lý.
- Ghi chú nội bộ của doanh nghiệp.
- Lịch phỏng vấn.
- Chống ứng tuyển trùng.

### 6.6. Matching thông minh

- Tính điểm phù hợp hai chiều.
- Hiển thị lý do được gợi ý.
- Xếp hạng vị trí cho sinh viên.
- Xếp hạng ứng viên cho doanh nghiệp.
- Phân tích kỹ năng còn thiếu.

### 6.7. Quản lý quá trình thực tập

- Phân công giảng viên.
- Kế hoạch và mốc thực tập.
- Nhật ký theo tuần.
- Nhận xét và yêu cầu chỉnh sửa.
- Cảnh báo trễ hạn.

### 6.8. Báo cáo và đánh giá

- Upload báo cáo giữa kỳ/cuối kỳ.
- Rubric đánh giá cấu hình được.
- Điểm doanh nghiệp, giảng viên và tự đánh giá.
- Công thức tổng hợp điểm.
- Xuất phiếu đánh giá.

### 6.9. Dashboard

**Sinh viên:** trạng thái ứng tuyển, vị trí gợi ý, hạn cần hoàn thành.

**Doanh nghiệp:** số ứng viên, funnel tuyển dụng, kỹ năng phổ biến.

**Giảng viên:** sinh viên phụ trách, tiến độ, cảnh báo.

**Admin:** số doanh nghiệp, vị trí, ứng tuyển, tỉ lệ có nơi thực tập và phân bố kỹ năng.

---

## 7. Thuật toán matching

### 7.1. Phiên bản đầu

Dùng weighted scoring, minh bạch và dễ đánh giá:

```text
match_score =
    skill_score        * 0.45 +
    experience_score   * 0.15 +
    education_score    * 0.10 +
    language_score     * 0.10 +
    location_score     * 0.10 +
    preference_score   * 0.10
```

`skill_score` có thể tính bằng Jaccard có trọng số:

```text
skill_score = tổng trọng số kỹ năng khớp / tổng trọng số kỹ năng vị trí yêu cầu
```

Quy tắc:

- Kỹ năng bắt buộc có trọng số cao hơn kỹ năng ưu tiên.
- Mức độ thành thạo phải được chuẩn hóa về cùng thang điểm.
- Điểm cuối nằm trong khoảng 0–100.
- Kết quả phải giải thích được: kỹ năng nào khớp, kỹ năng nào thiếu.

### 7.2. Đánh giá thuật toán

- Tạo ít nhất 100 hồ sơ và 30 vị trí dữ liệu mẫu.
- Nhờ 3–5 người đánh giá thủ công một tập cặp sinh viên - vị trí.
- So sánh Top-K của hệ thống với đánh giá thủ công.
- Dùng `Precision@5`, `Recall@5` hoặc `NDCG@5`.
- Đo thời gian phản hồi khi xếp hạng.
- Ghi rõ giới hạn của dữ liệu và trọng số chủ quan.

### 7.3. Nâng cấp nếu còn thời gian

- Điều chỉnh trọng số từ phản hồi người dùng.
- Semantic matching giữa mô tả dự án và mô tả công việc bằng embeddings.
- Không thay weighted scoring cho đến khi có dữ liệu đủ tốt để chứng minh mô hình mới tốt hơn.

---

## 8. Kiến trúc đề xuất

### 8.1. Công nghệ

- Frontend: React + TypeScript + MUI hoặc Ant Design.
- Backend: Spring Boot.
- Database: PostgreSQL.
- Migration: Flyway.
- Authentication: Spring Security + JWT.
- API documentation: OpenAPI/Swagger.
- File storage: MinIO; có thể thay bằng local storage trong môi trường phát triển.
- Email: SMTP hoặc dịch vụ sandbox khi demo.
- Charts: ECharts hoặc Recharts.
- Deployment: Docker Compose + Nginx.
- CI: GitHub Actions.

Redis chỉ thêm khi đã đo được nhu cầu cache hoặc xử lý job nền. Không thêm để trang trí kiến trúc.

### 8.2. Mô hình triển khai

```text
Browser
   |
 Nginx
   |-------------------|
React frontend    Spring Boot API
                         |------ PostgreSQL
                         |------ MinIO
                         |------ SMTP
```

Kiến trúc modular monolith. Không dùng microservices vì quy mô đồ án chưa cần.

### 8.3. Các package backend chính

```text
com.example.internship
├── auth
├── user
├── student
├── company
├── internship
├── application
├── matching
├── supervision
├── evaluation
├── notification
├── dashboard
└── common
```

---

## 9. Mô hình dữ liệu sơ bộ

### 9.1. Bảng chính

- `users`
- `roles`
- `user_roles`
- `student_profiles`
- `companies`
- `company_members`
- `lecturer_profiles`
- `skills`
- `student_skills`
- `internship_positions`
- `position_skills`
- `applications`
- `application_status_history`
- `saved_positions`
- `internship_assignments`
- `weekly_logs`
- `reports`
- `evaluation_rubrics`
- `evaluations`
- `evaluation_scores`
- `notifications`
- `files`
- `audit_logs`

### 9.2. Quan hệ quan trọng

- Một sinh viên có nhiều kỹ năng và ứng tuyển.
- Một doanh nghiệp có nhiều thành viên và vị trí.
- Một vị trí yêu cầu nhiều kỹ năng.
- Một ứng tuyển thuộc một sinh viên và một vị trí.
- Một sinh viên chỉ có tối đa một vị trí thực tập đã xác nhận trong cùng kỳ.
- Một phân công thực tập liên kết sinh viên, doanh nghiệp, vị trí và giảng viên.
- Một phân công có nhiều nhật ký, báo cáo và đánh giá.

### 9.3. Ràng buộc dữ liệu

- Unique email.
- Unique mã sinh viên.
- Unique `(student_id, position_id)` trong ứng tuyển.
- GPA trong khoảng hợp lệ.
- Hạn ứng tuyển không trước ngày mở.
- Chỉ doanh nghiệp đã duyệt mới được đăng vị trí.
- Chỉ người có quyền mới được đổi trạng thái ứng tuyển.
- Không xóa cứng hồ sơ đã tham gia quy trình; dùng trạng thái hoặc soft delete khi cần.

---

## 10. API chính

```text
POST   /api/auth/register
POST   /api/auth/login
POST   /api/auth/refresh
GET    /api/students/me
PUT    /api/students/me
POST   /api/students/me/cv
GET    /api/positions
GET    /api/positions/{id}
POST   /api/positions
PUT    /api/positions/{id}
POST   /api/positions/{id}/apply
GET    /api/applications/me
PATCH  /api/applications/{id}/status
GET    /api/matches/positions
GET    /api/matches/candidates/{positionId}
POST   /api/assignments
POST   /api/assignments/{id}/weekly-logs
POST   /api/assignments/{id}/reports
POST   /api/assignments/{id}/evaluations
GET    /api/dashboard/student
GET    /api/dashboard/company
GET    /api/dashboard/lecturer
GET    /api/dashboard/admin
```

API phải có phân trang, lọc, validate, mã lỗi thống nhất và OpenAPI documentation.

---

## 11. Yêu cầu phi chức năng

### Bảo mật

- Mật khẩu hash bằng BCrypt hoặc Argon2.
- Access token ngắn hạn; refresh token có thể thu hồi.
- Kiểm tra quyền ở backend, không dựa vào việc ẩn nút frontend.
- Validate loại file, kích thước và tên file.
- Chống SQL injection qua ORM/parameterized query.
- Cấu hình CORS rõ ràng.
- Rate limit các endpoint đăng nhập nếu triển khai công khai.
- Không commit secrets.

### Hiệu năng

- API danh sách dùng phân trang.
- Index cho khóa ngoại, trạng thái và trường tìm kiếm phổ biến.
- Tránh N+1 query.
- Mục tiêu P95 dưới 500 ms với dữ liệu kiểm thử thông thường, trừ upload và tác vụ nền.

### Chất lượng

- Migration DB có version.
- Global exception handler.
- Logging có request ID.
- Dữ liệu demo tái tạo được.
- Responsive cho desktop và mobile cơ bản.
- Các form có label, keyboard focus và thông báo lỗi dễ hiểu.

---

## 12. Chiến lược kiểm thử

### Backend

- Unit test cho matching, chuyển trạng thái và tính điểm.
- Integration test cho auth, ứng tuyển và phân quyền.
- Test DB bằng Testcontainers nếu môi trường cho phép.
- Kiểm tra quyền truy cập chéo giữa các vai trò.

### Frontend

- Test component quan trọng: login, form ứng tuyển, trạng thái.
- End-to-end cho luồng demo chính.

### Kịch bản bắt buộc

1. Sinh viên không thể đăng vị trí.
2. Doanh nghiệp chưa duyệt không thể mở tin.
3. Sinh viên không thể ứng tuyển hai lần cùng vị trí.
4. Doanh nghiệp không thể xem hồ sơ ngoài ứng tuyển của mình.
5. Chuyển trạng thái sai thứ tự bị từ chối.
6. Matching trả về điểm và lý do nhất quán.
7. Giảng viên chỉ đánh giá sinh viên được phân công.
8. Upload file sai định dạng bị chặn.

---

## 13. Kế hoạch thực hiện 10 tuần

### Tuần 1 — Khảo sát và chốt yêu cầu

- Tìm quy trình thực tập thực tế.
- Viết problem statement và stakeholder.
- Chốt scope, use case, trạng thái nghiệp vụ.
- Vẽ wireframe.

**Đầu ra:** đặc tả yêu cầu, use-case diagram, wireframe, backlog.

### Tuần 2 — Thiết kế

- Thiết kế ERD.
- Thiết kế API và mô hình phân quyền.
- Tạo repository, Docker Compose, CI.
- Tạo migration đầu tiên.

**Đầu ra:** ERD, OpenAPI nháp, skeleton chạy được.

### Tuần 3 — Auth và hồ sơ

- Auth, refresh token, quên mật khẩu.
- Role/permission.
- Hồ sơ sinh viên và doanh nghiệp.
- Upload CV.

**Nghiệm thu:** đăng nhập đủ bốn vai trò; quyền backend đúng.

### Tuần 4 — Vị trí thực tập

- CRUD vị trí.
- Quy trình duyệt tin.
- Search, filter, pagination.
- Trang chi tiết vị trí.

**Nghiệm thu:** doanh nghiệp đăng tin; admin duyệt; sinh viên tìm được tin.

### Tuần 5 — Ứng tuyển

- Nộp hồ sơ.
- Pipeline trạng thái.
- Lịch sử trạng thái.
- Lịch phỏng vấn và thông báo cơ bản.

**Nghiệm thu:** hoàn thành luồng ứng tuyển từ đầu đến kết quả.

### Tuần 6 — Matching

- Chuẩn hóa kỹ năng.
- Weighted scoring.
- Giải thích kết quả.
- Top vị trí và top ứng viên.
- Unit test thuật toán.

**Nghiệm thu:** kết quả xếp hạng ổn định, giải thích được.

### Tuần 7 — Quản lý thực tập

- Xác nhận nơi thực tập.
- Phân công giảng viên.
- Nhật ký tuần.
- Mốc tiến độ và cảnh báo.

**Nghiệm thu:** giảng viên theo dõi trọn quá trình một sinh viên.

### Tuần 8 — Báo cáo, đánh giá, dashboard

- Upload báo cáo.
- Rubric và tổng hợp điểm.
- Dashboard bốn vai trò.
- Export nếu còn thời gian.

**Nghiệm thu:** có báo cáo tổng hợp và dữ liệu biểu đồ đúng.

### Tuần 9 — Hardening và đánh giá

- Security review.
- Integration/E2E test.
- Tối ưu query và index.
- Tạo dữ liệu mẫu.
- Đánh giá matching và hiệu năng.

**Nghiệm thu:** không còn lỗi mức blocker/critical; có số liệu đánh giá.

### Tuần 10 — Triển khai và bảo vệ

- Deploy bằng Docker Compose.
- Hoàn thiện báo cáo, slide, poster nếu cần.
- Quay video dự phòng.
- Tập demo và trả lời phản biện.

**Nghiệm thu:** hệ thống chạy thật; demo 8–10 phút không cần thao tác ngoài kịch bản.

---

## 14. Mốc kiểm soát

### Milestone 1 — Cuối tuần 2

- Scope được chốt.
- ERD và API đủ để bắt đầu code.
- Project chạy bằng Docker.

### Milestone 2 — Cuối tuần 5

- MVP ứng tuyển hoạt động end-to-end.
- Auth và phân quyền đã test.

### Milestone 3 — Cuối tuần 8

- Toàn bộ nghiệp vụ chính hoàn thành.
- Matching, nhật ký, đánh giá và dashboard hoạt động.

### Milestone 4 — Cuối tuần 10

- Deploy, test, báo cáo và kịch bản bảo vệ hoàn chỉnh.

---

## 15. Definition of Done

Một tính năng chỉ hoàn thành khi:

- Nghiệp vụ và quyền truy cập đúng.
- Backend validate dữ liệu.
- API được mô tả trong OpenAPI.
- UI có loading, empty state và error state.
- Có test cho logic quan trọng.
- Không có lỗi console nghiêm trọng.
- Có dữ liệu demo.
- Đã kiểm tra trên môi trường Docker.

---

## 16. Dữ liệu demo

Chuẩn bị sẵn:

- 1 admin.
- 3 giảng viên.
- 10 doanh nghiệp.
- 30 vị trí thực tập.
- 100 sinh viên.
- 40 kỹ năng chuẩn hóa.
- 150–300 ứng tuyển ở nhiều trạng thái.
- Nhật ký và đánh giá cho ít nhất 10 sinh viên.

Tài khoản demo:

```text
student@example.com
company@example.com
lecturer@example.com
admin@example.com
```

Mật khẩu demo phải khác mật khẩu thật và chỉ dùng cho dữ liệu mẫu.

---

## 17. Kịch bản demo bảo vệ

Thời lượng mục tiêu: 8–10 phút.

1. Giới thiệu vấn đề và kiến trúc: 1 phút.
2. Sinh viên cập nhật hồ sơ, xem vị trí gợi ý: 1,5 phút.
3. Giải thích điểm matching và kỹ năng thiếu: 1 phút.
4. Sinh viên ứng tuyển: 1 phút.
5. Doanh nghiệp xử lý hồ sơ: 1 phút.
6. Giảng viên theo dõi nhật ký và đánh giá: 1,5 phút.
7. Admin xem dashboard: 1 phút.
8. Trình bày test, bảo mật, số liệu đánh giá: 1 phút.

Chuẩn bị video và ảnh chụp dự phòng nếu mạng hoặc server lỗi.

---

## 18. Cấu trúc báo cáo đề xuất

### Chương 1. Tổng quan

- Lý do chọn đề tài.
- Bài toán và mục tiêu.
- Đối tượng, phạm vi.
- Phương pháp thực hiện.

### Chương 2. Cơ sở lý thuyết và công nghệ

- Web application và REST API.
- Spring Boot, React, PostgreSQL.
- JWT và RBAC.
- Phương pháp matching và chỉ số đánh giá.

### Chương 3. Phân tích và thiết kế

- Khảo sát nghiệp vụ.
- Use case.
- Activity/sequence diagram.
- ERD và thiết kế DB.
- Kiến trúc hệ thống.
- Thiết kế bảo mật.

### Chương 4. Xây dựng hệ thống

- Backend.
- Frontend.
- Matching.
- Quản lý file, email và triển khai.
- Giao diện chính.

### Chương 5. Kiểm thử và đánh giá

- Môi trường kiểm thử.
- Test case và kết quả.
- Đánh giá matching.
- Đánh giá hiệu năng.
- Hạn chế.

### Chương 6. Kết luận và hướng phát triển

- Kết quả đạt được.
- Hạn chế.
- Hướng mở rộng.

---

## 19. Điểm nhấn khi bảo vệ

- Quy trình end-to-end, không phải CRUD rời rạc.
- Phân quyền bốn vai trò được kiểm soát ở backend.
- Matching minh bạch, có giải thích và số liệu đánh giá.
- Có ràng buộc trạng thái và lịch sử nghiệp vụ.
- Có test, migration, Docker, CI và triển khai thật.
- Dashboard trả lời được câu hỏi quản lý cụ thể.
- Scope hợp lý; không dùng AI chỉ để trang trí.

---

## 20. Rủi ro và phương án xử lý

| Rủi ro | Mức độ | Xử lý |
|---|---:|---|
| Scope quá lớn | Cao | Khóa MVP cuối tuần 2; phần nâng cao làm sau tuần 8 |
| Matching thiếu dữ liệu thật | Cao | Dùng weighted scoring, dữ liệu mẫu và đánh giá thủ công có kiểm soát |
| Upload/email gây chậm tiến độ | Trung bình | Dùng MinIO và SMTP sandbox; có adapter đơn giản |
| UI tốn thời gian | Trung bình | Dùng một UI library và design system cố định |
| Deploy lỗi sát ngày bảo vệ | Cao | Deploy từ tuần 3; backup video và local Docker |
| Lỗi phân quyền | Cao | Viết integration test theo ma trận vai trò - hành động |
| Báo cáo làm muộn | Cao | Viết song song từng chương từ tuần 1 |

---

## 21. Ưu tiên thực hiện

### P0 — phải hoàn thành

- Auth/RBAC.
- Hồ sơ.
- Vị trí.
- Ứng tuyển.
- Matching cơ bản.
- Theo dõi thực tập.
- Báo cáo và đánh giá.
- Dashboard cơ bản.
- Test luồng chính và deploy.

### P1 — nên hoàn thành

- Email notification.
- Lịch phỏng vấn.
- Dashboard nâng cao.
- Export báo cáo.
- Audit log.

### P2 — chỉ làm khi P0/P1 ổn định

- CV parser.
- Embedding/semantic matching.
- Cá nhân hóa từ lịch sử.
- Trợ lý hỏi đáp.

---

## 22. Checklist trước ngày bảo vệ

- [ ] Source code sạch, không chứa secret.
- [ ] README có hướng dẫn chạy bằng Docker.
- [ ] Migration chạy từ DB trống.
- [ ] Seed data và tài khoản demo hoạt động.
- [ ] Swagger/OpenAPI truy cập được.
- [ ] Test CI xanh.
- [ ] Không có lỗi blocker/critical.
- [ ] Demo online và local đều chạy.
- [ ] Dashboard có dữ liệu đẹp.
- [ ] Số liệu đánh giá matching đã đưa vào báo cáo.
- [ ] Slide không quá nhiều chữ.
- [ ] Video demo dự phòng đã lưu offline.
- [ ] Tập bảo vệ tối thiểu ba lần.

---

## 23. Việc cần làm ngay

1. Xác nhận tên đề tài với giảng viên.
2. Xin mẫu đề cương, báo cáo và tiêu chí chấm chính thức của PTIT hệ từ xa.
3. Khảo sát ít nhất 5 sinh viên, 2 doanh nghiệp hoặc người từng tuyển intern, 1 giảng viên nếu có thể.
4. Chốt use case và scope P0.
5. Vẽ ERD và wireframe.
6. Tạo repository và backlog 10 tuần.

> Lưu ý: yêu cầu chính thức của PTIT và giảng viên hướng dẫn luôn ưu tiên hơn kế hoạch này. Khi nhận được biểu mẫu hoặc tiêu chí chấm, cập nhật kế hoạch theo tài liệu chính thức.
