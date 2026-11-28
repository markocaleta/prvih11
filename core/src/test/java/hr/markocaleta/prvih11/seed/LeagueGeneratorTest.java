package hr.markocaleta.prvih11.seed;

import hr.markocaleta.prvih11.competition.Club;
import hr.markocaleta.prvih11.competition.Gameweek;
import hr.markocaleta.prvih11.competition.Match;
import hr.markocaleta.prvih11.player.Player;
import hr.markocaleta.prvih11.player.Position;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class LeagueGeneratorTest {

    private static final LocalDate FIRST_MATCHDAY = LocalDate.of(2026, 8, 1);
    private static final ZoneId ZAGREB = ZoneId.of("Europe/Zagreb");

    @Test
    void generatesTenClubsWithTwentyFivePlayersEach() {
        GeneratedLeague league = new LeagueGenerator(42).generate(FIRST_MATCHDAY);

        assertThat(league.clubs()).hasSize(10);
        assertThat(league.players()).hasSize(250);

        Map<Club, Map<Position, Long>> counts = league.players().stream()
                .collect(Collectors.groupingBy(Player::getClub,
                        Collectors.groupingBy(Player::getPosition, Collectors.counting())));

        assertThat(counts).hasSize(10);
        assertThat(counts.values()).allSatisfy(byPosition -> {
            assertThat(byPosition).containsEntry(Position.GK, 3L);
            assertThat(byPosition).containsEntry(Position.DEF, 8L);
            assertThat(byPosition).containsEntry(Position.MID, 8L);
            assertThat(byPosition).containsEntry(Position.FWD, 6L);
        });
    }

    @Test
    void sameSeedGivesSameData() {
        List<String> first = new LeagueGenerator(42).generate(FIRST_MATCHDAY).players().stream()
                .map(p -> p.getFirstName() + " " + p.getLastName() + " " + p.getRating() + " " + p.getPrice())
                .toList();

        List<String> second = new LeagueGenerator(42).generate(FIRST_MATCHDAY).players().stream()
                .map(p -> p.getFirstName() + " " + p.getLastName() + " " + p.getRating() + " " + p.getPrice())
                .toList();

        assertThat(first).isEqualTo(second);
    }

    @Test
    void ratingsAreWithinBoundsAndPricesAreAtLeastFour() {
        GeneratedLeague league = new LeagueGenerator(42).generate(FIRST_MATCHDAY);

        assertThat(league.players()).allSatisfy(player -> {
            assertThat(player.getRating()).isBetween(45, 90);
            assertThat(player.getPrice()).isGreaterThanOrEqualTo(new BigDecimal("4.0"));
        });
    }

    @Test
    void budgetSitsBetweenCheapestAndMostExpensiveSquad() {
        List<Player> players = new LeagueGenerator(42).generate(FIRST_MATCHDAY).players();
        BigDecimal budget = new BigDecimal("100.0");

        BigDecimal cheapest = sumOfCheapest(players, Position.GK, 2)
                .add(sumOfCheapest(players, Position.DEF, 5))
                .add(sumOfCheapest(players, Position.MID, 5))
                .add(sumOfCheapest(players, Position.FWD, 3));

        BigDecimal mostExpensive = sumOfMostExpensive(players, Position.GK, 2)
                .add(sumOfMostExpensive(players, Position.DEF, 5))
                .add(sumOfMostExpensive(players, Position.MID, 5))
                .add(sumOfMostExpensive(players, Position.FWD, 3));

        assertThat(cheapest).isLessThanOrEqualTo(budget);
        assertThat(mostExpensive).isGreaterThan(budget);
    }

    @Test
    void generatesThirtySixGameWeeksWithFiveMatchesEach() {
        GeneratedLeague league = new LeagueGenerator(42).generate(FIRST_MATCHDAY);

        assertThat(league.gameweeks()).hasSize(36);
        assertThat(league.matches()).hasSize(180);

        assertThat(league.gameweeks())
                .extracting(Gameweek::getNumber)
                .containsExactlyElementsOf(IntStream.rangeClosed(1, 36).boxed().toList());

        Map<Gameweek, Long> matchesPerGameweek = league.matches().stream()
                .collect(Collectors.groupingBy(Match::getGameweek, Collectors.counting()));

        assertThat(matchesPerGameweek).hasSize(36);
        assertThat(matchesPerGameweek.values()).allMatch(count -> count == 5);
    }

    @Test
    void deadlineIsOneHourBeforeFirstKickoff() {
        GeneratedLeague league = new LeagueGenerator(42).generate(FIRST_MATCHDAY);

        assertThat(league.gameweeks()).allSatisfy(gameweek -> {
            Instant earliestKickoff = league.matches().stream()
                    .filter(match -> match.getGameweek() == gameweek)
                    .map(Match::getKickoff)
                    .min(Comparator.naturalOrder())
                    .orElseThrow();

            assertThat(gameweek.getDeadline()).isEqualTo(earliestKickoff.minus(Duration.ofHours(1)));
        });
    }

    @Test
    void gameweeksAreOneWeekApart() {
        List<Gameweek> gameweeks = new LeagueGenerator(42).generate(FIRST_MATCHDAY).gameweeks();

        for (int k = 0; k < gameweeks.size() - 1; k++) {
            LocalDate thisWeek = gameweeks.get(k).getDeadline().atZone(ZAGREB).toLocalDate();
            LocalDate nextWeek = gameweeks.get(k + 1).getDeadline().atZone(ZAGREB).toLocalDate();

            assertThat(nextWeek).isEqualTo(thisWeek.plusWeeks(1));
        }
    }

    @Test
    void kickoffsAreAtFixedLocalTimesInZagreb() {
        GeneratedLeague league = new LeagueGenerator(42).generate(FIRST_MATCHDAY);

        assertThat(league.matches()).allSatisfy(match ->
                assertThat(match.getKickoff().atZone(ZAGREB).toLocalTime())
                        .isIn(LocalTime.of(15, 0), LocalTime.of(17, 30), LocalTime.of(20, 0)));
    }

    @Test
    void firstMatchdayMustBeSaturday() {
        LeagueGenerator generator = new LeagueGenerator(42);
        LocalDate monday = LocalDate.of(2026, 8, 3);

        assertThatThrownBy(() -> generator.generate(monday))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static BigDecimal sumOfCheapest(List<Player> players, Position position, int count) {
        return players.stream()
                .filter(p -> p.getPosition() == position)
                .map(Player::getPrice)
                .sorted()
                .limit(count)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal sumOfMostExpensive(List<Player> players, Position position, int count) {
        return players.stream()
                .filter(p -> p.getPosition() == position)
                .map(Player::getPrice)
                .sorted(Comparator.reverseOrder())
                .limit(count)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
