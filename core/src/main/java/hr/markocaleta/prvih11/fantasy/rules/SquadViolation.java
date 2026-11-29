package hr.markocaleta.prvih11.fantasy.rules;

import hr.markocaleta.prvih11.player.Position;

import java.math.BigDecimal;

public sealed interface SquadViolation {

    record WrongSquadSize(int expected, int actual) implements SquadViolation {}

    record DuplicatePlayer(Long playerId) implements SquadViolation {}

    record PositionQuota(Position position, int expected, int actual) implements SquadViolation {}

    record BudgetExceeded(BigDecimal total, BigDecimal limit) implements SquadViolation {}

    record TooManyFromClub(Long clubId, int count, int limit) implements SquadViolation {}

    record WrongStarterCount(int expected, int actual) implements SquadViolation {}

    record InvalidFormation(int goalkeepers, int defenders, int midfielders, int forwards) implements SquadViolation {}
}
