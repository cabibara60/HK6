package vn.ptit.movie.web;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import vn.ptit.movie.dto.*;
import vn.ptit.movie.service.MovieSearchService;

@RestController
@RequestMapping("/api")
public class MovieController {
  private final MovieSearchService service;

  public MovieController(MovieSearchService service) {
    this.service = service;
  }

  @GetMapping("/genres")
  public List<GenreDto> genres() {
    return service.listActiveGenres();
  }

  @GetMapping("/movies")
  public MoviePageDto search(
      @RequestParam(defaultValue = "") String keyword,
      @RequestParam(required = false) Long genreId,
      @RequestParam(required = false) Integer year,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "6") int size) {
    return searchValidated(new SearchRequest(keyword, genreId, year, page, size));
  }

  private MoviePageDto searchValidated(SearchRequest request) {
    if (request.keyword().length() > 200
        || request.page() < 0
        || request.size() < 1
        || request.size() > 50
        || (request.genreId() != null && request.genreId() < 1)
        || (request.year() != null && (request.year() < 1000 || request.year() > 9999)))
      throw new ApiException(400, "Bộ lọc không hợp lệ: năm 1000–9999, trang từ 0, cỡ trang 1–50.");
    return service.search(request);
  }
}
