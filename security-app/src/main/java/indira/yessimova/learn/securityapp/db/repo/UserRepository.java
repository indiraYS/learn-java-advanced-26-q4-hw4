package indira.yessimova.learn.securityapp.db.repo;

import indira.yessimova.learn.securityapp.db.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    List<User> findAllByBlockUntilIsNotNullAndBlockUntilIsAfter(LocalDateTime blockUntil);


    @Modifying(clearAutomatically = true)
    @Query(value = """
            UPDATE users 
            SET attempts = attempts + 1, 
                block_until = (CASE WHEN attempts = 2 THEN (now() + interval '5 minutes') ELSE block_until END)
            WHERE id = :id AND attempts = :attempts
            """, nativeQuery = true)
    int incrementAttempts(@Param("id") Integer userId, @Param("attempts") Integer attempts);
}
