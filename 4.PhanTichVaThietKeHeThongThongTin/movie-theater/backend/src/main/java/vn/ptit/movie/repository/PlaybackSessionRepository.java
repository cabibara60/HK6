package vn.ptit.movie.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ptit.movie.domain.PlaybackSession;

public interface PlaybackSessionRepository extends JpaRepository<PlaybackSession, UUID> {}
