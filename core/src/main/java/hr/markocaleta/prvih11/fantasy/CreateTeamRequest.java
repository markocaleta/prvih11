package hr.markocaleta.prvih11.fantasy;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateTeamRequest(
        @NotNull Long seasonId,
        @NotBlank @Size(max = 100) String name,
        @NotNull List<@NotNull @Valid SquadEntry> squad) {

    public record SquadEntry(@NotNull Long playerId, boolean starter) {}
}
