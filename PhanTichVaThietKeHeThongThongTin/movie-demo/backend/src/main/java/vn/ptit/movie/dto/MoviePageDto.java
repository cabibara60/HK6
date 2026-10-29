package vn.ptit.movie.dto;

import jakarta.validation.constraints.*;
import java.util.*;
import vn.ptit.movie.domain.*;

public record MoviePageDto(List<MovieSummaryDto> items, int page, int size, long totalElements) {}
