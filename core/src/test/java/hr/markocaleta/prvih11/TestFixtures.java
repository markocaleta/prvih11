package hr.markocaleta.prvih11;

import hr.markocaleta.prvih11.fantasy.SquadEntryRequest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public final class TestFixtures {

    public static final long SEASON_ID = 1L;

    public static final List<SquadEntryRequest> VALID_SQUAD = List.of(
            new SquadEntryRequest(1L, true), new SquadEntryRequest(26L, false),
            new SquadEntryRequest(4L, true), new SquadEntryRequest(29L, true),
            new SquadEntryRequest(54L, true), new SquadEntryRequest(79L, true),
            new SquadEntryRequest(104L, false), new SquadEntryRequest(12L, true),
            new SquadEntryRequest(37L, true), new SquadEntryRequest(62L, true),
            new SquadEntryRequest(87L, true), new SquadEntryRequest(112L, false),
            new SquadEntryRequest(70L, true), new SquadEntryRequest(95L, true),
            new SquadEntryRequest(120L, false));

    private TestFixtures() {
    }

    public static void resetFantasyData(JdbcTemplate jdbc) {
        jdbc.update("delete from gameweek_lineup");
        jdbc.update("delete from fantasy_team_player");
        jdbc.update("delete from fantasy_team");
        jdbc.update("update gameweek set status = 'OPEN', deadline = now() + interval '7 days' where number = 1");
    }
}
