package hr.markocaleta.prvih11.fantasy.rules;

import hr.markocaleta.prvih11.player.Position;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public final class SquadRules {

    private static final int SQUAD_SIZE = 15;
    private static final int STARTERS = 11;

    private SquadRules() {
    }

    public static List<SquadViolation> check(List<SquadPick> picks, SquadLimits limits) {
        List<SquadViolation> violations = new ArrayList<>();

        checkSize(picks, violations);
        checkDuplicates(picks, violations);
        checkPositionQuotas(picks, violations);
        checkBudget(picks, limits.budget(), violations);
        checkClubLimit(picks, limits.maxPerClub(), violations);
        checkStarters(picks, violations);

        return violations;
    }

    private static void checkSize(List<SquadPick> picks, List<SquadViolation> violations) {
        if (picks.size() != SQUAD_SIZE) {
            violations.add(new SquadViolation.WrongSquadSize(SQUAD_SIZE, picks.size()));
        }
    }

    private static void checkDuplicates(List<SquadPick> picks, List<SquadViolation> violations) {
        Set<Long> seen = new HashSet<>();
        for (SquadPick pick : picks) {
            if (!seen.add(pick.playerId())) {
                violations.add(new SquadViolation.DuplicatePlayer(pick.playerId()));
            }
        }
    }

    private static void checkPositionQuotas(List<SquadPick> picks, List<SquadViolation> violations) {
        Map<Position, Long> counts = picks.stream()
                .collect(Collectors.groupingBy(SquadPick::position, Collectors.counting()));

        for (Position position : Position.values()) {
            int expected = quotaFor(position);
            int actual = counts.getOrDefault(position, 0L).intValue();

            if (actual != expected) {
                violations.add(new SquadViolation.PositionQuota(position, expected, actual));
            }
        }
    }

    private static void checkBudget(List<SquadPick> picks, BigDecimal budget, List<SquadViolation> violations) {

        BigDecimal priceSum = picks.stream()
                .map(SquadPick::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (priceSum.compareTo(budget) > 0) {
            violations.add(new SquadViolation.BudgetExceeded(priceSum, budget));
        }
    }

    private static void checkClubLimit(List<SquadPick> picks, int maxPerClub, List<SquadViolation> violations) {
        Map<Long, Long> counts = picks.stream()
                .collect(Collectors.groupingBy(SquadPick::clubId, Collectors.counting()));

        for (Map.Entry<Long, Long> entry : counts.entrySet()) {
            Long clubId = entry.getKey();
            int count = entry.getValue().intValue();

            if (count > maxPerClub) {
                violations.add(new SquadViolation.TooManyFromClub(clubId, count, maxPerClub));
            }
        }
    }

    private static void checkStarters(List<SquadPick> picks, List<SquadViolation> violations) {
        List<SquadPick> starters = picks.stream().filter(SquadPick::starter).toList();

        if (starters.size() != STARTERS) {
            violations.add(new SquadViolation.WrongStarterCount(STARTERS, starters.size()));
            return;
        }
        checkFormation(starters, violations);
    }

    private static void checkFormation(List<SquadPick> picks, List<SquadViolation> violations) {
        Map<Position, Long> counts = picks.stream()
                .collect(Collectors.groupingBy(SquadPick::position, Collectors.counting()));

        long goalkeepers = counts.getOrDefault(Position.GK, 0L);
        long defenders = counts.getOrDefault(Position.DEF, 0L);
        long midfielders = counts.getOrDefault(Position.MID, 0L);
        long forwards = counts.getOrDefault(Position.FWD, 0L);

        boolean valid = goalkeepers == 1
                && between(defenders, 3, 5)
                && between(midfielders, 2, 5)
                && between(forwards, 1, 3);

        if (!valid) {
            violations.add(new SquadViolation.InvalidFormation(
                    (int) goalkeepers, (int) defenders, (int) midfielders, (int) forwards));
        }
    }

    private static int quotaFor(Position position) {
        return switch (position) {
            case GK -> 2;
            case DEF -> 5;
            case MID -> 5;
            case FWD -> 3;
        };
    }

    private static boolean between(long value, int min, int max) {
        return value >= min && value <= max;
    }
}
