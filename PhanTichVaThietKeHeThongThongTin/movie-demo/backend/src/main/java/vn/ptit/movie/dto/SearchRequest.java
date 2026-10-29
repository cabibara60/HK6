package vn.ptit.movie.dto;

import jakarta.validation.constraints.*;
import java.util.*;
import vn.ptit.movie.domain.*;

public record SearchRequest(
    @Size(max = 200) String keyword,
    @Min(1) Long genreId,
    @Min(1000) @Max(9999) Integer year,
    @Min(0) int page,
    @Min(1) @Max(50) int size) {}
