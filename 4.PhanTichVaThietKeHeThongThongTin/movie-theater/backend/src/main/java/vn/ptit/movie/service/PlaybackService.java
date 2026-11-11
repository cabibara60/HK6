package vn.ptit.movie.service;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.ptit.movie.domain.*;
import vn.ptit.movie.dto.*;
import vn.ptit.movie.repository.*;
import vn.ptit.movie.web.ApiException;

@Service
public class PlaybackService {
  private final MovieRepository movies;
  private final PlaybackSessionRepository sessions;
  private final SecureRandom random = new SecureRandom();

  public PlaybackService(MovieRepository movies, PlaybackSessionRepository sessions) {
    this.movies = movies;
    this.sessions = sessions;
  }

  @Transactional
  public PlaybackStartDto start(Long movieId) {
    Movie movie =
        movies.findById(movieId).orElseThrow(() -> new ApiException(404, "Không tìm thấy phim."));
    if (!movie.isAvailable()) throw new ApiException(409, "Phim hiện không khả dụng.");
    byte[] bytes = new byte[32];
    random.nextBytes(bytes);
    String key = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    PlaybackSession session = new PlaybackSession();
    session.setSessionId(UUID.randomUUID());
    session.setMovie(movie);
    session.setOwnerKeyHash(hash(key));
    session.setPositionSeconds(0);
    session.setStatus(PlaybackStatus.CREATED);
    session.setStartedAt(Instant.now());
    session.setLastEventSeq(0L);
    sessions.save(session);
    return new PlaybackStartDto(
        session.getSessionId(),
        key,
        movie.getMediaUrl(),
        movie.getDurationSeconds(),
        session.getStatus());
  }

  @Transactional(readOnly = true)
  public PlaybackStateDto getState(UUID id, String key) {
    return state(owned(id, key));
  }

  @Transactional
  public PlaybackStateDto update(UUID id, String key, PlaybackEventDto event) {
    PlaybackSession session = owned(id, key);
    session.applyEvent(event.event(), event.positionSeconds(), event.eventSeq());
    sessions.flush();
    return state(session);
  }

  private PlaybackSession owned(UUID id, String key) {
    if (key == null || key.length() != 43) throw new ApiException(403, "Khóa phiên không hợp lệ.");
    PlaybackSession session =
        sessions.findById(id).orElseThrow(() -> new ApiException(404, "Không tìm thấy phiên xem."));
    if (!MessageDigest.isEqual(
        hash(key).getBytes(StandardCharsets.US_ASCII),
        session.getOwnerKeyHash().getBytes(StandardCharsets.US_ASCII)))
      throw new ApiException(403, "Khóa phiên không hợp lệ.");
    return session;
  }

  private PlaybackStateDto state(PlaybackSession s) {
    return new PlaybackStateDto(
        s.getSessionId(),
        s.getStatus(),
        s.getPositionSeconds(),
        s.getLastEventSeq(),
        s.getMovie().getDurationSeconds());
  }

  private String hash(String key) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException impossible) {
      throw new IllegalStateException(impossible);
    }
  }
}
