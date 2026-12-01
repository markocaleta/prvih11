package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.fantasy.rules.SquadViolation;

public record ViolationResponse(String code, String message) {

    public static ViolationResponse from(SquadViolation violation) {
        return new ViolationResponse(violation.getClass().getSimpleName(), describe(violation));
    }

    private static String describe(SquadViolation violation) {
        return switch (violation) {
            case SquadViolation.WrongSquadSize(int expected, int actual) ->
                    "Squad must have %d players, but has %d".formatted(expected, actual);
            case SquadViolation.DuplicatePlayer(Long playerId) ->
                    "Player %d is selected more than once".formatted(playerId);
            case SquadViolation.PositionQuota(var position, int expected, int actual) ->
                    "Squad must have %d %s players, but has %d".formatted(expected, position, actual);
            case SquadViolation.BudgetExceeded(var total, var limit) ->
                    "Squad costs %s, but the budget is %s".formatted(total, limit);
            case SquadViolation.TooManyFromClub(Long clubId, int count, int limit) ->
                    "Club %d has %d players in the squad, the limit is %d".formatted(clubId, count, limit);
            case SquadViolation.WrongStarterCount(int expected, int actual) ->
                    "Starting XI must have %d players, but has %d".formatted(expected, actual);
            case SquadViolation.InvalidFormation(int gk, int def, int mid, int fwd) ->
                    "Invalid formation: %d GK, %d DEF, %d MID, %d FWD".formatted(gk, def, mid, fwd);
        };
    }
}
