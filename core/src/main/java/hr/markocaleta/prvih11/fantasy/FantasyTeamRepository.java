package hr.markocaleta.prvih11.fantasy;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FantasyTeamRepository extends JpaRepository<FantasyTeam, Long> {

    boolean existsByUserIdAndSeasonId(Long userId, Long seasonId);
}
