package vn.ptit.movie.dto;

import jakarta.validation.constraints.*;
import java.util.*;
import vn.ptit.movie.domain.*;

public record PlaybackStateDto(
    UUID sessionId,
    PlaybackStatus status,
    int positionSeconds,
    long lastEventSeq,
    int durationSeconds) {}
