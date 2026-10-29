package vn.ptit.movie.repository;

import org.springframework.data.jpa.repository.*;
import vn.ptit.movie.domain.Movie;

public interface MovieRepository
    extends JpaRepository<Movie, Long>, JpaSpecificationExecutor<Movie> {}
