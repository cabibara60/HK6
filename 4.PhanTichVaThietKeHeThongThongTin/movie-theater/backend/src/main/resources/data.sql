INSERT INTO genres(genre_id,name,description,status) VALUES (1,'Phiêu lưu','Những chuyến hành trình','ACTIVE'),(2,'Khoa học viễn tưởng','Thế giới của ngày mai','ACTIVE'),(3,'Đời sống','Những câu chuyện thường ngày','ACTIVE'),(4,'Thể loại đã ẩn','Dữ liệu kiểm tra BR01','INACTIVE') ON CONFLICT DO NOTHING;
INSERT INTO movies(movie_id,title,synopsis,release_year,duration_seconds,poster_url,media_url,status) VALUES
 (1,'Chạm đến bình minh','Một hành trình tìm lại những điều giản dị. Phim minh họa cho bài tập.',2026,30,'/posters/1.svg','/media/demo.mp4','AVAILABLE'),
 (2,'Phía bên kia quỹ đạo','Tín hiệu từ một thế giới xa xôi. Phim minh họa cho bài tập.',2025,30,'/posters/2.svg','/media/demo.mp4','AVAILABLE'),
 (3,'Một ngày rất khác','Những cuộc gặp tình cờ thay đổi một ngày bình thường.',2024,30,'/posters/3.svg','/media/demo.mp4','AVAILABLE'),
 (4,'Đi qua mùa hạ','Một chuyến đi, vài người bạn và nhiều kỷ niệm.',2026,30,'/posters/4.svg','/media/demo.mp4','AVAILABLE'),
 (5,'Thành phố ngày mai','Tìm hơi ấm con người giữa thành phố tương lai.',2025,30,'/posters/5.svg','/media/demo.mp4','AVAILABLE'),
 (6,'Những ngày bình yên','Một câu chuyện nhỏ về gia đình và sự trở về.',2023,30,'/posters/6.svg','/media/demo.mp4','AVAILABLE'),
 (7,'Dọc theo miền gió','Theo những ngọn gió đến vùng đất chưa từng biết.',2024,30,'/posters/7.svg','/media/demo.mp4','AVAILABLE'),
 (8,'Bản đồ những vì sao','Những người bạn khám phá bầu trời và chính mình.',2026,30,'/posters/8.svg','/media/demo.mp4','AVAILABLE'),
 (9,'Phim chưa phát hành','Bản ghi ẩn để kiểm tra điều kiện AVAILABLE.',2026,30,'/posters/1.svg','/media/demo.mp4','UNAVAILABLE') ON CONFLICT DO NOTHING;
INSERT INTO movie_genre(movie_id,genre_id) VALUES (1,1),(1,3),(2,2),(3,3),(4,1),(5,2),(6,3),(7,1),(8,1),(8,2),(9,1) ON CONFLICT DO NOTHING;
SELECT setval(pg_get_serial_sequence('movies','movie_id'),(SELECT max(movie_id) FROM movies));
SELECT setval(pg_get_serial_sequence('genres','genre_id'),(SELECT max(genre_id) FROM genres));
