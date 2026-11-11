package vn.ptit.movie.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.ptit.movie.domain.*;

public interface GenreRepository extends JpaRepository<Genre, Long> {
  List<Genre> findByStatusOrderByNameAsc(GenreStatus status);
}
