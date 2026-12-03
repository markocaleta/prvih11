package hr.markocaleta.prvih11.fantasy;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateSquadRequest(@NotNull Long seasonId,
                                 @NotNull Long version,
                                 @NotNull List<@NotNull @Valid SquadEntryRequest> squad) {
}
