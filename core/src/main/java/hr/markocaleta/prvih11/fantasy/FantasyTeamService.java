package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.common.NotFoundException;
import hr.markocaleta.prvih11.competition.Season;
import hr.markocaleta.prvih11.competition.SeasonRepository;
import hr.markocaleta.prvih11.player.Player;
import hr.markocaleta.prvih11.player.PlayerRepository;
import hr.markocaleta.prvih11.user.AppUser;
import hr.markocaleta.prvih11.user.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FantasyTeamService {

    private final FantasyTeamRepository fantasyTeamRepository;
    private final SeasonRepository seasonRepository;
    private final PlayerRepository playerRepository;
    private final CurrentUser currentUser;

    @Transactional
    public FantasyTeamResponse create(CreateTeamRequest request) {
        AppUser user = currentUser.get();

        Season season = seasonRepository.findById(request.seasonId())
                .orElseThrow(() -> new NotFoundException("Season not found: " + request.seasonId()));

        List<Long> playerIds = request.squad().stream()
                .map(CreateTeamRequest.SquadEntry::playerId)
                .distinct()
                .toList();

        List<Player> players = playerRepository.findByIdInAndClubCompetitionId(
                playerIds, season.getCompetition().getId());

        Set<Long> foundIds = players.stream().map(Player::getId).collect(Collectors.toSet());
        List<Long> missingIds = playerIds.stream().filter(id -> !foundIds.contains(id)).toList();
        if (!missingIds.isEmpty()) {
            throw new NotFoundException("Players not found in this competition: " + missingIds);
        }

        Set<SquadSlot> squad = request.squad().stream()
                .map(entry -> new SquadSlot(entry.playerId(), entry.starter()))
                .collect(Collectors.toSet());

        FantasyTeam team = fantasyTeamRepository.save(new FantasyTeam(user, season, request.name(), squad));
        return FantasyTeamResponse.from(team, players);
    }
}
