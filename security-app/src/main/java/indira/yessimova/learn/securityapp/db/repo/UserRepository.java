package indira.yessimova.learn.securityapp.db.repo;

import indira.yessimova.learn.securityapp.db.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    List<User> findAllByBlockUntilIsNotNullAndBlockUntilIsAfter(LocalDateTime blockUntil);
}
