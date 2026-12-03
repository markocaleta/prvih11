package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.player.Player;
import hr.markocaleta.prvih11.player.PlayerResponse;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record FantasyTeamResponse(Long id, String name, long version, List<SquadPlayerResponse> squad) {

    public record SquadPlayerResponse(PlayerResponse player, boolean starter) {}

    public static FantasyTeamResponse from(FantasyTeam team, List<Player> players) {
        Map<Long, Player> playersById = players.stream()
                .collect(Collectors.toMap(Player::getId, player -> player));

        List<SquadPlayerResponse> squad = team.getSquad().stream()
                .map(squadSlot -> new SquadPlayerResponse(
                        PlayerResponse.from(playersById.get(squadSlot.playerId())),
                        squadSlot.starter()))
                .sorted(Comparator.comparing(SquadPlayerResponse::starter, Comparator.reverseOrder())
                        .thenComparing(entry -> entry.player().position())
                        .thenComparing(entry -> entry.player.id()))
                .toList();

        return new FantasyTeamResponse(team.getId(), team.getName(), team.getVersion(), squad);
    }
}
