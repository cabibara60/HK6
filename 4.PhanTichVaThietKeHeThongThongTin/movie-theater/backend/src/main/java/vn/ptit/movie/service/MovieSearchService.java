package vn.ptit.movie.service;

import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ptit.movie.domain.*;
import vn.ptit.movie.dto.*;
import vn.ptit.movie.repository.*;
import vn.ptit.movie.web.ApiException;

@Service
@Transactional(readOnly = true)
public class MovieSearchService {
  private final MovieRepository movies;
  private final GenreRepository genres;

  public MovieSearchService(MovieRepository movies, GenreRepository genres) {
    this.movies = movies;
    this.genres = genres;
  }

  public List<GenreDto> listActiveGenres() {
    return genres.findByStatusOrderByNameAsc(GenreStatus.ACTIVE).stream()
        .map(g -> new GenreDto(g.getGenreId(), g.getName()))
        .toList();
  }

  public MoviePageDto search(SearchRequest request) {
    Specification<Movie> spec =
        (root, q, cb) -> cb.equal(root.get("status"), MovieStatus.AVAILABLE);
    String keyword =
        request.keyword() == null
            ? ""
            : request.keyword().strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    if (!keyword.isBlank()) {
      String pattern = "%" + keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
      spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("title")), pattern, '!'));
    }
    if (request.genreId() != null) {
      Genre genre =
          genres
              .findById(request.genreId())
              .filter(Genre::isActive)
              .orElseThrow(() -> new ApiException(400, "Thể loại không hợp lệ."));
      spec =
          spec.and(
              (root, q, cb) -> cb.equal(root.join("genres").get("genreId"), genre.getGenreId()));
    }
    if (request.year() != null)
      spec = spec.and((root, q, cb) -> cb.equal(root.get("releaseYear"), request.year()));
    var page =
        movies.findAll(
            spec,
            PageRequest.of(
                request.page(),
                request.size(),
                Sort.by(Sort.Order.desc("releaseYear"), Sort.Order.desc("movieId"))));
    var items =
        page.getContent().stream()
            .map(
                m ->
                    new MovieSummaryDto(
                        m.getMovieId(),
                        m.getTitle(),
                        m.getSynopsis(),
                        m.getReleaseYear(),
                        m.getDurationSeconds(),
                        m.getPosterUrl(),
                        m.getGenres().stream()
                            .filter(Genre::isActive)
                            .sorted(Comparator.comparing(Genre::getName))
                            .map(g -> new GenreDto(g.getGenreId(), g.getName()))
                            .toList()))
            .toList();
    return new MoviePageDto(items, page.getNumber(), page.getSize(), page.getTotalElements());
  }
}
