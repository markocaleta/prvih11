package hr.markocaleta.prvih11.competition;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface GameweekRepository extends JpaRepository<Gameweek, Long> {

    Optional<Gameweek> findFirstByDeadlineAfterOrderByDeadlineAsc(Instant now);
}
