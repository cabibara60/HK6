package vn.ptit.movie.dto;

import jakarta.validation.constraints.*;
import java.util.*;
import vn.ptit.movie.domain.*;

public record MovieSummaryDto(
    Long movieId,
    String title,
    String synopsis,
    Integer releaseYear,
    Integer durationSeconds,
    String posterUrl,
    List<GenreDto> genres) {}
