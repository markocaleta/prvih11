package hr.markocaleta.prvih11.fantasy;

import jakarta.validation.constraints.NotNull;

public record SquadEntryRequest(@NotNull Long playerId, boolean starter) {}
