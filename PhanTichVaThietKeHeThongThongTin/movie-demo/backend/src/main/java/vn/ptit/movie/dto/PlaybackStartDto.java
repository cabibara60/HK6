package vn.ptit.movie.dto;

import jakarta.validation.constraints.*;
import java.util.*;
import vn.ptit.movie.domain.*;

public record PlaybackStartDto(
    UUID sessionId,
    String playbackKey,
    String mediaUrl,
    int durationSeconds,
    PlaybackStatus status) {}
