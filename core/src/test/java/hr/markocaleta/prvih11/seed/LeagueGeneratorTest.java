package hr.markocaleta.prvih11.seed;

import hr.markocaleta.prvih11.competition.Club;
import hr.markocaleta.prvih11.player.Player;
import hr.markocaleta.prvih11.player.Position;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;


class LeagueGeneratorTest {

    @Test
    void generatesTenClubsWithTwentyFivePlayersEach() {
        GeneratedLeague league = new LeagueGenerator(42).generate();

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
        List<String> first = new LeagueGenerator(42).generate().players().stream()
                .map(p -> p.getFirstName() + " " + p.getLastName() + " " + p.getRating() + " " + p.getPrice())
                .toList();

        List<String> second = new LeagueGenerator(42).generate().players().stream()
                .map(p -> p.getFirstName() + " " + p.getLastName() + " " + p.getRating() + " " + p.getPrice())
                .toList();

        assertThat(first).isEqualTo(second);
    }

    @Test
    void ratingsAreWithinBoundsAndPricesAreAtLeastFour() {
        GeneratedLeague league = new LeagueGenerator(42).generate();

        assertThat(league.players()).allSatisfy(player -> {
            assertThat(player.getRating()).isBetween(45, 90);
            assertThat(player.getPrice()).isGreaterThanOrEqualTo(new BigDecimal("4.0"));
        });
    }

    @Test
    void budgetSitsBetweenCheapestAndMostExpensiveSquad() {
        List<Player> players = new LeagueGenerator(42).generate().players();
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
