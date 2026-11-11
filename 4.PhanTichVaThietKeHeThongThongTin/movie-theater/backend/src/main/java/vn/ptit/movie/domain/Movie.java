package vn.ptit.movie.domain;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "movies")
public class Movie {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long movieId;

  private String title;

  private String synopsis;

  private Integer releaseYear;

  private Integer durationSeconds;

  private String posterUrl;

  private String mediaUrl;

  @Enumerated(EnumType.STRING)
  private MovieStatus status;

  @ManyToMany
  @JoinTable(
      name = "movie_genre",
      joinColumns = @JoinColumn(name = "movie_id"),
      inverseJoinColumns = @JoinColumn(name = "genre_id"))
  private Set<Genre> genres;

  public Long getMovieId() {
    return movieId;
  }

  public void setMovieId(Long value) {
    movieId = value;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String value) {
    title = value;
  }

  public String getSynopsis() {
    return synopsis;
  }

  public void setSynopsis(String value) {
    synopsis = value;
  }

  public Integer getReleaseYear() {
    return releaseYear;
  }

  public void setReleaseYear(Integer value) {
    releaseYear = value;
  }

  public Integer getDurationSeconds() {
    return durationSeconds;
  }

  public void setDurationSeconds(Integer value) {
    durationSeconds = value;
  }

  public String getPosterUrl() {
    return posterUrl;
  }

  public void setPosterUrl(String value) {
    posterUrl = value;
  }

  public String getMediaUrl() {
    return mediaUrl;
  }

  public void setMediaUrl(String value) {
    mediaUrl = value;
  }

  public MovieStatus getStatus() {
    return status;
  }

  public void setStatus(MovieStatus value) {
    status = value;
  }

  public Set<Genre> getGenres() {
    return genres;
  }

  public void setGenres(Set<Genre> value) {
    genres = value;
  }

  public boolean isAvailable() {
    return status == MovieStatus.AVAILABLE;
  }
}
