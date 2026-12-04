package hr.markocaleta.prvih11.fantasy;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface FantasyTeamRepository extends JpaRepository<FantasyTeam, Long> {

    boolean existsByUserIdAndSeasonId(Long userId, Long seasonId);

    @EntityGraph(attributePaths = {"squad", "season.competition"})
    Optional<FantasyTeam> findByUserIdAndSeasonId(Long userId, Long seasonId);

    @Modifying
    @Query(value = """
        INSERT INTO gameweek_lineup (gameweek_id, fantasy_team_id, player_id, starter)
        SELECT :gameweekId, ftp.fantasy_team_id, ftp.player_id, ftp.starter
        FROM fantasy_team_player ftp
        JOIN fantasy_team ft ON ft.id = ftp.fantasy_team_id
        WHERE ft.season_id = :seasonId
        """, nativeQuery = true)
    int snapshotLineups(Long gameweekId, Long seasonId);
}
