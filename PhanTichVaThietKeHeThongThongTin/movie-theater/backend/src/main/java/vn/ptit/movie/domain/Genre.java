package vn.ptit.movie.domain;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "genres")
public class Genre {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long genreId;

  private String name;

  private String description;

  @Enumerated(EnumType.STRING)
  private GenreStatus status;

  public Long getGenreId() {
    return genreId;
  }

  public void setGenreId(Long value) {
    genreId = value;
  }

  public String getName() {
    return name;
  }

  public void setName(String value) {
    name = value;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String value) {
    description = value;
  }

  public GenreStatus getStatus() {
    return status;
  }

  public void setStatus(GenreStatus value) {
    status = value;
  }

  public boolean isActive() {
    return status == GenreStatus.ACTIVE;
  }
}
