package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.common.ConflictException;
import hr.markocaleta.prvih11.common.NotFoundException;
import hr.markocaleta.prvih11.competition.Competition;
import hr.markocaleta.prvih11.competition.Season;
import hr.markocaleta.prvih11.competition.SeasonRepository;
import hr.markocaleta.prvih11.fantasy.rules.SquadLimits;
import hr.markocaleta.prvih11.fantasy.rules.SquadPick;
import hr.markocaleta.prvih11.fantasy.rules.SquadRules;
import hr.markocaleta.prvih11.fantasy.rules.SquadViolation;
import hr.markocaleta.prvih11.player.Player;
import hr.markocaleta.prvih11.player.PlayerRepository;
import hr.markocaleta.prvih11.user.AppUser;
import hr.markocaleta.prvih11.user.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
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
        if (fantasyTeamRepository.existsByUserIdAndSeasonId(user.getId(), season.getId())) {
            throw new ConflictException("You already have a team in this season");
        }

        List<Long> playerIds = request.squad().stream()
                .map(CreateTeamRequest.SquadEntry::playerId)
                .distinct()
                .toList();

        List<Player> players = playerRepository.findByIdInAndClubCompetitionId(
                playerIds, season.getCompetition().getId());

        Map<Long, Player> playersById = players.stream()
                .collect(Collectors.toMap(Player::getId, Function.identity()));

        List<Long> missingIds = playerIds.stream()
                .filter(id -> !playersById.containsKey(id))
                .toList();
        if (!missingIds.isEmpty()) {
            throw new NotFoundException("Players not found in this competition: " + missingIds);
        }

        List<SquadPick> picks = request.squad().stream()
                .map(entry -> toPick(entry, playersById))
                .toList();

        Competition competition = season.getCompetition();
        SquadLimits limits = new SquadLimits(competition.getBudget(), competition.getMaxPerClub());

        List<SquadViolation> violations = SquadRules.check(picks, limits);
        if (!violations.isEmpty()) {
            throw new SquadRuleViolationException(violations);
        }

        Set<SquadSlot> squad = request.squad().stream()
                .map(entry -> new SquadSlot(entry.playerId(), entry.starter()))
                .collect(Collectors.toSet());

        FantasyTeam team = fantasyTeamRepository.save(new FantasyTeam(user, season, request.name(), squad));
        return FantasyTeamResponse.from(team, players);
    }

    private SquadPick toPick(CreateTeamRequest.SquadEntry entry, Map<Long, Player> playersById) {
        Player player = playersById.get(entry.playerId());
        return new SquadPick(player.getId(), player.getPosition(),
                player.getClub().getId(), player.getPrice(), entry.starter());
    }
}
