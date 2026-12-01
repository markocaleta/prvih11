package hr.markocaleta.prvih11.fantasy;

import java.util.List;

public record CreateTeamRequest(Long seasonId, String name, List<SquadEntry> squad) {

    public record SquadEntry(Long playerId, boolean starter) {}
}
