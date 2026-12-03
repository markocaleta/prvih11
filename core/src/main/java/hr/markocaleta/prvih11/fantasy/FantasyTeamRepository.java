package hr.markocaleta.prvih11.fantasy;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FantasyTeamRepository extends JpaRepository<FantasyTeam, Long> {

    boolean existsByUserIdAndSeasonId(Long userId, Long seasonId);

    @EntityGraph(attributePaths = {"squad", "season.competition"})
    Optional<FantasyTeam> findByUserIdAndSeasonId(Long userId, Long seasonId);
}
