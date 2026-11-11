package vn.ptit.movie.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "playback_sessions")
public class PlaybackSession {
  @Id private UUID sessionId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "movie_id", nullable = false)
  private Movie movie;

  @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.CHAR)
  @Column(columnDefinition = "char(64)", length = 64)
  private String ownerKeyHash;

  private Integer positionSeconds;

  @Enumerated(EnumType.STRING)
  private PlaybackStatus status;

  private Instant startedAt;

  private Instant endedAt;

  private Long lastEventSeq;
  @Version private Long version;

  public UUID getSessionId() {
    return sessionId;
  }

  public void setSessionId(UUID value) {
    sessionId = value;
  }

  public Movie getMovie() {
    return movie;
  }

  public void setMovie(Movie value) {
    movie = value;
  }

  public String getOwnerKeyHash() {
    return ownerKeyHash;
  }

  public void setOwnerKeyHash(String value) {
    ownerKeyHash = value;
  }

  public Integer getPositionSeconds() {
    return positionSeconds;
  }

  public void setPositionSeconds(Integer value) {
    positionSeconds = value;
  }

  public PlaybackStatus getStatus() {
    return status;
  }

  public void setStatus(PlaybackStatus value) {
    status = value;
  }

  public Instant getStartedAt() {
    return startedAt;
  }

  public void setStartedAt(Instant value) {
    startedAt = value;
  }

  public Instant getEndedAt() {
    return endedAt;
  }

  public void setEndedAt(Instant value) {
    endedAt = value;
  }

  public Long getLastEventSeq() {
    return lastEventSeq;
  }

  public void setLastEventSeq(Long value) {
    lastEventSeq = value;
  }

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long value) {
    version = value;
  }

  public boolean isTerminal() {
    return status == PlaybackStatus.ENDED || status == PlaybackStatus.FAILED;
  }

  public void applyEvent(PlaybackEvent event, int position, long sequence) {
    if (position < 0 || position > movie.getDurationSeconds())
      throw new vn.ptit.movie.web.ApiException(400, "Vị trí phát không hợp lệ.");
    if (sequence <= lastEventSeq) return;
    if (isTerminal())
      throw new vn.ptit.movie.web.ApiException(409, "Phiên đã kết thúc. Hãy mở phiên mới.");
    switch (event) {
      case PLAY -> status = PlaybackStatus.PLAYING;
      case PAUSE -> {
        if (status == PlaybackStatus.CREATED)
          throw new vn.ptit.movie.web.ApiException(409, "Video chưa được phát.");
        status = PlaybackStatus.PAUSED;
      }
      case SEEK -> {}
      case ENDED -> {
        if (status != PlaybackStatus.PLAYING)
          throw new vn.ptit.movie.web.ApiException(409, "Video chưa ở trạng thái đang phát.");
        status = PlaybackStatus.ENDED;
        endedAt = Instant.now();
      }
      case ERROR -> {
        status = PlaybackStatus.FAILED;
        endedAt = Instant.now();
      }
    }
    positionSeconds = position;
    lastEventSeq = sequence;
  }
}
