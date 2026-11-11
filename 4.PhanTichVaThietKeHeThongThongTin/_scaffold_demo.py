from pathlib import Path
import textwrap
root=Path('movie-demo')
def put(path,text):
 p=root/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(textwrap.dedent(text).strip()+'\n',encoding='utf-8')
put('.gitignore','''
node_modules/
target/
dist/
.env
*.log
.idea/
.runtime/
''')
put('backend/pom.xml','''
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
 <modelVersion>4.0.0</modelVersion>
 <parent><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-parent</artifactId><version>3.5.7</version><relativePath/></parent>
 <groupId>vn.ptit</groupId><artifactId>movie-demo</artifactId><version>0.0.1-SNAPSHOT</version>
 <properties><java.version>21</java.version></properties>
 <dependencies>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-data-jpa</artifactId></dependency>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-validation</artifactId></dependency>
  <dependency><groupId>org.postgresql</groupId><artifactId>postgresql</artifactId><scope>runtime</scope></dependency>
 </dependencies>
 <build><plugins><plugin><groupId>org.springframework.boot</groupId><artifactId>spring-boot-maven-plugin</artifactId></plugin></plugins></build>
</project>
''')
base='backend/src/main/java/vn/ptit/movie/'
def java(path,text):put(base+path,text)
java('MovieApplication.java','''
package vn.ptit.movie;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
public class MovieApplication {
 public static void main(String[] args) { SpringApplication.run(MovieApplication.class, args); }
}
''')
for name,values in {'MovieStatus':'AVAILABLE, UNAVAILABLE','GenreStatus':'ACTIVE, INACTIVE','PlaybackStatus':'CREATED, PLAYING, PAUSED, ENDED, FAILED','PlaybackEvent':'PLAY, PAUSE, SEEK, ENDED, ERROR'}.items():
 java('domain/'+name+'.java',f'package vn.ptit.movie.domain;\npublic enum {name} {{ {values} }}')
entities={
 'Movie':('movies',[
 ('@Id @GeneratedValue(strategy = GenerationType.IDENTITY)','Long','movieId'),('','String','title'),('','String','synopsis'),('','Integer','releaseYear'),('','Integer','durationSeconds'),('','String','posterUrl'),('','String','mediaUrl'),('@Enumerated(EnumType.STRING)','MovieStatus','status'),('@ManyToMany @JoinTable(name="movie_genre", joinColumns=@JoinColumn(name="movie_id"), inverseJoinColumns=@JoinColumn(name="genre_id"))','Set<Genre>','genres')], 'public boolean isAvailable() { return status == MovieStatus.AVAILABLE; }'),
 'Genre':('genres',[
 ('@Id @GeneratedValue(strategy = GenerationType.IDENTITY)','Long','genreId'),('','String','name'),('','String','description'),('@Enumerated(EnumType.STRING)','GenreStatus','status')],'public boolean isActive() { return status == GenreStatus.ACTIVE; }'),
 'PlaybackSession':('playback_sessions',[
 ('@Id','UUID','sessionId'),('@ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="movie_id", nullable=false)','Movie','movie'),('','String','ownerKeyHash'),('','Integer','positionSeconds'),('@Enumerated(EnumType.STRING)','PlaybackStatus','status'),('','Instant','startedAt'),('','Instant','endedAt'),('','Long','lastEventSeq'),('@Version','Long','version')],'''
 public boolean isTerminal() { return status == PlaybackStatus.ENDED || status == PlaybackStatus.FAILED; }
 public void update(PlaybackEvent event, int position, long sequence) {
  if (position < 0 || position > movie.getDurationSeconds()) throw new vn.ptit.movie.web.ApiException(400, "Vị trí phát không hợp lệ.");
  if (sequence <= lastEventSeq) return;
  if (isTerminal()) throw new vn.ptit.movie.web.ApiException(409, "Phiên đã kết thúc. Hãy mở phiên mới.");
  switch (event) {
   case PLAY -> status = PlaybackStatus.PLAYING;
   case PAUSE -> {
    if (status == PlaybackStatus.CREATED) throw new vn.ptit.movie.web.ApiException(409, "Video chưa được phát.");
    status = PlaybackStatus.PAUSED;
   }
   case SEEK -> { }
   case ENDED -> {
    if (status != PlaybackStatus.PLAYING) throw new vn.ptit.movie.web.ApiException(409, "Video chưa ở trạng thái đang phát.");
    status = PlaybackStatus.ENDED; endedAt = Instant.now();
   }
   case ERROR -> { status = PlaybackStatus.FAILED; endedAt = Instant.now(); }
  }
  positionSeconds = position; lastEventSeq = sequence;
 }
''')}
for name,(table,fields,methods) in entities.items():
 text=f'package vn.ptit.movie.domain;\nimport jakarta.persistence.*;\nimport java.util.*;\nimport java.time.Instant;\n@Entity @Table(name="{table}")\npublic class {name} {{\n'
 for annotation,typ,field in fields:text+=f' {annotation}\n private {typ} {field};\n'
 for _,typ,field in fields:
  cap=field[0].upper()+field[1:];text+=f' public {typ} get{cap}() {{ return {field}; }}\n public void set{cap}({typ} value) {{ {field} = value; }}\n'
 java('domain/'+name+'.java',text+methods+'\n}')
dtos={
 'GenreDto':'Long genreId, String name',
 'MovieSummaryDto':'Long movieId, String title, String synopsis, Integer releaseYear, Integer durationSeconds, String posterUrl, List<GenreDto> genres',
 'MoviePageDto':'List<MovieSummaryDto> items, int page, int size, long totalElements',
 'SearchRequest':'@Size(max=200) String keyword, @Min(1) Long genreId, @Min(1000) @Max(9999) Integer year, @Min(0) int page, @Min(1) @Max(50) int size',
 'PlaybackStartDto':'UUID sessionId, String playbackKey, String mediaUrl, int durationSeconds, PlaybackStatus status',
 'PlaybackEventDto':'@NotNull PlaybackEvent event, @NotNull @Min(0) Integer positionSeconds, @NotNull @Min(1) Long eventSeq',
 'PlaybackStateDto':'UUID sessionId, PlaybackStatus status, int positionSeconds, long lastEventSeq, int durationSeconds',
 'ErrorDto':'String code, String message, Map<String, String> fieldErrors, String requestId'}
for name,fields in dtos.items():java('dto/'+name+'.java',f'package vn.ptit.movie.dto;\nimport java.util.*;\nimport vn.ptit.movie.domain.*;\nimport jakarta.validation.constraints.*;\npublic record {name}({fields}) {{}}')
java('repository/MovieRepository.java','''
package vn.ptit.movie.repository;
import org.springframework.data.jpa.repository.*;
import vn.ptit.movie.domain.Movie;
public interface MovieRepository extends JpaRepository<Movie, Long>, JpaSpecificationExecutor<Movie> {}
''')
java('repository/GenreRepository.java','''
package vn.ptit.movie.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ptit.movie.domain.*;
public interface GenreRepository extends JpaRepository<Genre, Long> {
 List<Genre> findByStatusOrderByNameAsc(GenreStatus status);
}
''')
java('repository/PlaybackSessionRepository.java','''
package vn.ptit.movie.repository;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ptit.movie.domain.PlaybackSession;
public interface PlaybackSessionRepository extends JpaRepository<PlaybackSession, UUID> {}
''')
java('service/MovieSearchService.java',r'''
package vn.ptit.movie.service;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import vn.ptit.movie.domain.*;
import vn.ptit.movie.dto.*;
import vn.ptit.movie.repository.*;
import vn.ptit.movie.web.ApiException;
@Service @Transactional(readOnly=true)
public class MovieSearchService {
 private final MovieRepository movies; private final GenreRepository genres;
 public MovieSearchService(MovieRepository movies, GenreRepository genres) { this.movies=movies; this.genres=genres; }
 public List<GenreDto> getGenres() { return genres.findByStatusOrderByNameAsc(GenreStatus.ACTIVE).stream().map(g -> new GenreDto(g.getGenreId(),g.getName())).toList(); }
 public MoviePageDto search(SearchRequest request) {
  Specification<Movie> spec=(root,q,cb)->cb.equal(root.get("status"),MovieStatus.AVAILABLE);
  String keyword=request.keyword()==null?"":request.keyword().strip().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);
  if (!keyword.isBlank()) {
   String pattern="%"+keyword.replace("\\","\\\\").replace("%","\\%").replace("_","\\_")+"%";
   spec=spec.and((root,q,cb)->cb.like(cb.lower(root.get("title")),pattern,'\\'));
  }
  if (request.genreId()!=null) {
   Genre genre=genres.findById(request.genreId()).filter(Genre::isActive).orElseThrow(()->new ApiException(400,"Thể loại không hợp lệ."));
   spec=spec.and((root,q,cb)->cb.equal(root.join("genres").get("genreId"),genre.getGenreId()));
  }
  if (request.year()!=null) spec=spec.and((root,q,cb)->cb.equal(root.get("releaseYear"),request.year()));
  var page=movies.findAll(spec,PageRequest.of(request.page(),request.size(),Sort.by(Sort.Order.desc("releaseYear"),Sort.Order.desc("movieId"))));
  var items=page.getContent().stream().map(m -> new MovieSummaryDto(m.getMovieId(),m.getTitle(),m.getSynopsis(),m.getReleaseYear(),m.getDurationSeconds(),m.getPosterUrl(),m.getGenres().stream().filter(Genre::isActive).sorted(Comparator.comparing(Genre::getName)).map(g->new GenreDto(g.getGenreId(),g.getName())).toList())).toList();
  return new MoviePageDto(items,page.getNumber(),page.getSize(),page.getTotalElements());
 }
}
'''.replace('\\"','"'))
java('service/PlaybackService.java','''
package vn.ptit.movie.service;
import java.util.*;
import java.time.Instant;
import java.security.*;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ptit.movie.domain.*;
import vn.ptit.movie.dto.*;
import vn.ptit.movie.repository.*;
import vn.ptit.movie.web.ApiException;
@Service
public class PlaybackService {
 private final MovieRepository movies; private final PlaybackSessionRepository sessions;
 private final SecureRandom random=new SecureRandom();
 public PlaybackService(MovieRepository movies,PlaybackSessionRepository sessions) { this.movies=movies; this.sessions=sessions; }
 @Transactional public PlaybackStartDto start(Long movieId) {
  Movie movie=movies.findById(movieId).orElseThrow(()->new ApiException(404,"Không tìm thấy phim."));
  if (!movie.isAvailable()) throw new ApiException(409,"Phim hiện không khả dụng.");
  byte[] bytes=new byte[32]; random.nextBytes(bytes); String key=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  PlaybackSession session=new PlaybackSession();session.setSessionId(UUID.randomUUID());session.setMovie(movie);session.setOwnerKeyHash(hash(key));session.setPositionSeconds(0);session.setStatus(PlaybackStatus.CREATED);session.setStartedAt(Instant.now());session.setLastEventSeq(0L);
  sessions.save(session);
  return new PlaybackStartDto(session.getSessionId(),key,movie.getMediaUrl(),movie.getDurationSeconds(),session.getStatus());
 }
 @Transactional(readOnly=true) public PlaybackStateDto getState(UUID id,String key) { return state(owned(id,key)); }
 @Transactional public PlaybackStateDto update(UUID id,String key,PlaybackEventDto event) {
  PlaybackSession session=owned(id,key);session.update(event.event(),event.positionSeconds(),event.eventSeq());sessions.flush();return state(session);
 }
 private PlaybackSession owned(UUID id,String key) {
  if (key==null || key.length()!=43) throw new ApiException(403,"Khóa phiên không hợp lệ.");
  PlaybackSession session=sessions.findById(id).orElseThrow(()->new ApiException(404,"Không tìm thấy phiên xem."));
  if (!MessageDigest.isEqual(hash(key).getBytes(StandardCharsets.US_ASCII),session.getOwnerKeyHash().getBytes(StandardCharsets.US_ASCII))) throw new ApiException(403,"Khóa phiên không hợp lệ.");
  return session;
 }
 private PlaybackStateDto state(PlaybackSession s) { return new PlaybackStateDto(s.getSessionId(),s.getStatus(),s.getPositionSeconds(),s.getLastEventSeq(),s.getMovie().getDurationSeconds()); }
 private String hash(String key) {
  try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8))); }
  catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
 }
}
''')
java('web/ApiException.java','''
package vn.ptit.movie.web;
public class ApiException extends RuntimeException {
 private final int status;
 public ApiException(int status,String message) { super(message);this.status=status; }
 public int getStatus() { return status; }
}
''')
java('web/MovieController.java','''
package vn.ptit.movie.web;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import vn.ptit.movie.dto.*;
import vn.ptit.movie.service.MovieSearchService;
@RestController @RequestMapping("/api")
public class MovieController {
 private final MovieSearchService service;
 public MovieController(MovieSearchService service) { this.service=service; }
 @GetMapping("/genres") public List<GenreDto> genres() { return service.getGenres(); }
 @GetMapping("/movies") public MoviePageDto search(@RequestParam(defaultValue="") String keyword,@RequestParam(required=false) Long genreId,@RequestParam(required=false) Integer year,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="6") int size) {
  return searchValidated(new SearchRequest(keyword,genreId,year,page,size));
 }
 private MoviePageDto searchValidated(SearchRequest request) {
  if (request.keyword().length()>200 || request.page()<0 || request.size()<1 || request.size()>50 || (request.genreId()!=null && request.genreId()<1) || (request.year()!=null && (request.year()<1000 || request.year()>9999))) throw new ApiException(400,"Bộ lọc không hợp lệ: năm 1000–9999, trang từ 0, cỡ trang 1–50.");
  return service.search(request);
 }
}
''')
java('web/PlaybackController.java','''
package vn.ptit.movie.web;
import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import vn.ptit.movie.dto.*;
import vn.ptit.movie.service.PlaybackService;
@RestController @RequestMapping("/api")
public class PlaybackController {
 private final PlaybackService service;
 public PlaybackController(PlaybackService service) { this.service=service; }
 @PostMapping("/movies/{id}/playback") public PlaybackStartDto start(@PathVariable Long id) { return service.start(id); }
 @GetMapping("/playback/{id}") public PlaybackStateDto get(@PathVariable UUID id,@RequestHeader(value="X-Playback-Key",required=false) String key) { return service.getState(id,key); }
 @PutMapping("/playback/{id}/state") public PlaybackStateDto update(@PathVariable UUID id,@RequestHeader(value="X-Playback-Key",required=false) String key,@Valid @RequestBody PlaybackEventDto event) { return service.update(id,key,event); }
}
''')
java('web/ApiExceptionHandler.java','''
package vn.ptit.movie.web;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.OptimisticLockingFailureException;
import vn.ptit.movie.dto.ErrorDto;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(ApiException.class) public ResponseEntity<ErrorDto> api(ApiException e) { return response(e.getStatus(),e.getMessage(),Map.of()); }
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ErrorDto> invalid(MethodArgumentNotValidException e) {
  Map<String,String> fields=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(f->fields.put(f.getField(),f.getDefaultMessage()));
  return response(400,"Dữ liệu gửi lên không hợp lệ.",fields);
 }
 @ExceptionHandler({MethodArgumentTypeMismatchException.class,HttpMessageNotReadableException.class}) public ResponseEntity<ErrorDto> malformed(Exception e) { return response(400,"Sai định dạng dữ liệu.",Map.of()); }
 @ExceptionHandler(OptimisticLockingFailureException.class) public ResponseEntity<ErrorDto> conflict(Exception e) { return response(409,"Phiên đang được cập nhật. Hãy đồng bộ lại.",Map.of()); }
 @ExceptionHandler(Exception.class) public ResponseEntity<ErrorDto> unexpected(Exception e) {
  String id=UUID.randomUUID().toString();org.slf4j.LoggerFactory.getLogger(getClass()).error("Request failed: {}",id,e);
  return ResponseEntity.internalServerError().body(new ErrorDto("HTTP_500","Không thể xử lý yêu cầu lúc này.",Map.of(),id));
 }
 private ResponseEntity<ErrorDto> response(int status,String message,Map<String,String> fields) { return ResponseEntity.status(status).body(new ErrorDto("HTTP_"+status,message,fields,UUID.randomUUID().toString())); }
}
''')
put('backend/src/main/resources/application.yml','''
server:
  port: 8080
spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5433/movie_demo}
    username: ${DB_USER:movie_demo}
    password: ${DB_PASSWORD:movie_demo_local}
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: validate
  sql:
    init:
      mode: always
''')
put('backend/src/main/resources/schema.sql','''
CREATE TABLE IF NOT EXISTS movies (
 movie_id bigint GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
 title varchar(255) NOT NULL, synopsis varchar(2000), release_year integer NOT NULL CHECK(release_year BETWEEN 1000 AND 9999),
 duration_seconds integer NOT NULL CHECK(duration_seconds>0), poster_url varchar(255),media_url varchar(255) NOT NULL,
 status varchar(12) NOT NULL CHECK(status IN ('AVAILABLE','UNAVAILABLE'))
);
CREATE TABLE IF NOT EXISTS genres (
 genre_id bigint GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,name varchar(255) UNIQUE NOT NULL,description varchar(1000),status varchar(10) NOT NULL CHECK(status IN ('ACTIVE','INACTIVE'))
);
CREATE TABLE IF NOT EXISTS movie_genre (
 movie_id bigint REFERENCES movies(movie_id) ON DELETE RESTRICT,genre_id bigint REFERENCES genres(genre_id) ON DELETE RESTRICT,PRIMARY KEY(movie_id,genre_id)
);
CREATE TABLE IF NOT EXISTS playback_sessions (
 session_id uuid PRIMARY KEY,movie_id bigint NOT NULL REFERENCES movies(movie_id) ON DELETE RESTRICT,owner_key_hash varchar(64) NOT NULL,
 position_seconds integer NOT NULL DEFAULT 0 CHECK(position_seconds>=0),status varchar(12) NOT NULL CHECK(status IN ('CREATED','PLAYING','PAUSED','ENDED','FAILED')),
 started_at timestamptz NOT NULL,ended_at timestamptz,last_event_seq bigint NOT NULL DEFAULT 0 CHECK(last_event_seq>=0),version bigint NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_movie_search ON movies(status,release_year DESC,movie_id DESC);
CREATE INDEX IF NOT EXISTS idx_genre_movies ON movie_genre(genre_id,movie_id);
CREATE INDEX IF NOT EXISTS idx_session_movie ON playback_sessions(movie_id);
''')
put('backend/src/main/resources/data.sql','''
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
''')
print('Backend scaffold created')
