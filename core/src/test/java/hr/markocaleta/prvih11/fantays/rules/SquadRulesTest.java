package hr.markocaleta.prvih11.fantays.rules;

import hr.markocaleta.prvih11.fantasy.rules.SquadLimits;
import hr.markocaleta.prvih11.fantasy.rules.SquadPick;
import hr.markocaleta.prvih11.fantasy.rules.SquadRules;
import hr.markocaleta.prvih11.fantasy.rules.SquadViolation;
import hr.markocaleta.prvih11.player.Position;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SquadRulesTest {

    private static final SquadLimits LIMITS = new SquadLimits(new BigDecimal("100.0"), 3);

    @Test
    void validSquadHasNoViolations() {
        assertThat(SquadRules.check(validSquad(), LIMITS)).isEmpty();
    }

    @Test
    void squadMustHaveFifteenPlayers() {
        List<SquadPick> squad = new ArrayList<>(validSquad());
        squad.removeLast();

        assertThat(SquadRules.check(squad, LIMITS))
                .contains(new SquadViolation.WrongSquadSize(15, 14));
    }

    @Test
    void samePlayerCannotAppearTwice() {
        List<SquadPick> squad = new ArrayList<>(validSquad());
        squad.set(1, withPlayerId(squad.get(1), 1));

        assertThat(SquadRules.check(squad, LIMITS))
                .containsExactly(new SquadViolation.DuplicatePlayer(1L));
    }

    @Test
    void positionsMustMatchQuota() {
        List<SquadPick> squad = new ArrayList<>(validSquad());
        squad.set(6, withPosition(squad.get(6), Position.GK));

        assertThat(SquadRules.check(squad, LIMITS))
                .containsExactlyInAnyOrder(
                        new SquadViolation.PositionQuota(Position.GK, 2, 3),
                        new SquadViolation.PositionQuota(Position.DEF, 5, 4));
    }

    @Test
    void squadCostingExactlyTheBudgetIsAllowed() {
        List<SquadPick> squad = new ArrayList<>(validSquad());
        squad.set(0, withPrice(squad.get(0), "16.0"));

        assertThat(SquadRules.check(squad, LIMITS)).isEmpty();
    }

    @Test
    void squadOverBudgetIsRejected() {
        List<SquadPick> squad = new ArrayList<>(validSquad());
        squad.set(0, withPrice(squad.get(0), "16.5"));

        assertThat(SquadRules.check(squad, LIMITS))
                .containsExactly(new SquadViolation.BudgetExceeded(new BigDecimal("100.5"), new BigDecimal("100.0")));
    }

    @Test
    void atMostThreePlayersFromSameClub() {
        List<SquadPick> squad = new ArrayList<>(validSquad());
        squad.set(1, withClub(squad.get(1), 2));

        assertThat(SquadRules.check(squad, LIMITS))
                .containsExactly(new SquadViolation.TooManyFromClub(2L, 4, 3));
    }

    @Test
    void exactlyElevenStarters() {
        List<SquadPick> squad = new ArrayList<>(validSquad());
        squad.set(13, withStarter(squad.get(13), false));

        assertThat(SquadRules.check(squad, LIMITS))
                .containsExactly(new SquadViolation.WrongStarterCount(11, 10));
    }

    @Test
    void startersMustFormValidFormation() {
        List<SquadPick> squad = new ArrayList<>(validSquad());
        squad.set(1, withStarter(squad.get(1), true));
        squad.set(13, withStarter(squad.get(13), false));

        assertThat(SquadRules.check(squad, LIMITS))
                .containsExactly(new SquadViolation.InvalidFormation(2, 4, 4, 1));
    }

    @Test
    void allViolationsAreReportedAtOnce() {
        List<SquadPick> squad = new ArrayList<>(validSquad());
        squad.removeLast();
        squad.set(0, withPrice(squad.get(0), "40.0"));

        assertThat(SquadRules.check(squad, LIMITS))
                .containsExactlyInAnyOrder(
                        new SquadViolation.WrongSquadSize(15, 14),
                        new SquadViolation.PositionQuota(Position.FWD, 3, 2),
                        new SquadViolation.BudgetExceeded(new BigDecimal("118.0"), new BigDecimal("100.0")));
    }

    private static List<SquadPick> validSquad() {
        long id = 1;
        List<SquadPick> picks = new ArrayList<>(picks(Position.GK, 2, 1, id));
        id += 2;
        picks.addAll(picks(Position.DEF, 5, 4, id));
        id += 5;
        picks.addAll(picks(Position.MID, 5, 4, id));
        id += 5;
        picks.addAll(picks(Position.FWD, 3, 2, id));
        return picks;
    }

    private static List<SquadPick> picks(Position position, int count, int starters, long firstId) {
        List<SquadPick> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            long playerId = firstId + i;
            long clubId = playerId % 5 + 1;
            result.add(new SquadPick(playerId, position, clubId, new BigDecimal("6.0"), i < starters));
        }
        return result;
    }

    private static SquadPick withPlayerId(SquadPick p, long playerId) {
        return new SquadPick(playerId, p.position(), p.clubId(), p.price(), p.starter());
    }

    private static SquadPick withPosition(SquadPick p, Position position) {
        return new SquadPick(p.playerId(), position, p.clubId(), p.price(), p.starter());
    }

    private static SquadPick withClub(SquadPick p, long clubId) {
        return new SquadPick(p.playerId(), p.position(), clubId, p.price(), p.starter());
    }

    private static SquadPick withPrice(SquadPick p, String price) {
        return new SquadPick(p.playerId(), p.position(), p.clubId(), new BigDecimal(price), p.starter());
    }

    private static SquadPick withStarter(SquadPick p, boolean starter) {
        return new SquadPick(p.playerId(), p.position(), p.clubId(), p.price(), starter);
    }
}
