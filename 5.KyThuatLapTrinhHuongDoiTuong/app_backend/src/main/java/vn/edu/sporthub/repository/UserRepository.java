package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;

import java.util.Optional;

// Repository truy vấn và khóa bảng users.
public interface UserRepository extends JpaRepository<User, Long> {
    // Tìm người dùng theo email.
    Optional<User> findByEmail(String email);

    // Khóa ghi người dùng theo email.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.email=:email")
    Optional<User> lockByEmail(String email);

    // Khóa ghi người dùng theo ID.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id=:id")
    Optional<User> lockById(Long id);
}
