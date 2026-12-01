package hr.markocaleta.prvih11.competition;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    @EntityGraph(attributePaths = {"homeClub", "awayClub"})
    List<Match> findByGameweekIdOrderByKickoffAsc(Long gameweekId);
}
