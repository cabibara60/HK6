package vn.ptit.movie.dto;

import jakarta.validation.constraints.*;
import java.util.*;
import vn.ptit.movie.domain.*;

public record PlaybackEventDto(
    @NotNull PlaybackEvent event,
    @NotNull @Min(0) Integer positionSeconds,
    @NotNull @Min(1) Long eventSeq) {}
