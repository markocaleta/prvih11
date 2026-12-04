package hr.markocaleta.prvih11.competition;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface GameweekRepository extends JpaRepository<Gameweek, Long> {

    Optional<Gameweek> findFirstByDeadlineAfterOrderByDeadlineAsc(Instant now);

    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<Gameweek> findFirstBySeasonIdAndStatusOrderByNumberAsc(Long seasonId, GameweekStatus status);

    List<Gameweek> findByStatusAndDeadlineLessThanEqual(GameweekStatus status, Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Gameweek> findWithLockById(Long id);
}
