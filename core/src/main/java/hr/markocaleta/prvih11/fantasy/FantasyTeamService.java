package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.common.ConflictException;
import hr.markocaleta.prvih11.common.NotFoundException;
import hr.markocaleta.prvih11.competition.*;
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

import java.time.Clock;
import java.time.Instant;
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
    private final GameweekRepository gameweekRepository;
    private final Clock clock;

    @Transactional
    public FantasyTeamResponse create(CreateTeamRequest request) {
        AppUser user = currentUser.get();

        Season season = seasonRepository.findById(request.seasonId())
                .orElseThrow(() -> new NotFoundException("Season not found: " + request.seasonId()));

        requireOpenGameweek(season);

        if (fantasyTeamRepository.existsByUserIdAndSeasonId(user.getId(), season.getId())) {
            throw new ConflictException("You already have a team in this season");
        }

        List<Player> players = loadValidSquad(request.squad(), season);

        FantasyTeam team = fantasyTeamRepository.save(new FantasyTeam(user, season, request.name(), toSlots(request.squad())));
        return FantasyTeamResponse.from(team, players);
    }

    @Transactional
    public FantasyTeamResponse getMine(Long seasonId) {
        AppUser user = currentUser.get();
        FantasyTeam team = findOwnTeam(user, seasonId);
        List<Long> playerIds = team.getSquad().stream().map(SquadSlot::playerId).toList();
        List<Player> players = playerRepository.findByIdInAndClubCompetitionId(
                playerIds, team.getSeason().getCompetition().getId());

        return FantasyTeamResponse.from(team, players);
    }

    @Transactional
    public FantasyTeamResponse updateSquad(UpdateSquadRequest request) {
        AppUser user = currentUser.get();
        FantasyTeam team = findOwnTeam(user, request.seasonId());

        requireOpenGameweek(team.getSeason());

        if (team.getVersion() != request.version()) {
            throw new ConflictException("Your team was changed in the meantime. Reload it and try again.");
        }

        List<Player> players = loadValidSquad(request.squad(), team.getSeason());
        team.replaceSquad(toSlots(request.squad()));
        fantasyTeamRepository.flush();
        return FantasyTeamResponse.from(team, players);
    }

    private SquadPick toPick(SquadEntryRequest entry, Map<Long, Player> playersById) {
        Player player = playersById.get(entry.playerId());
        return new SquadPick(player.getId(), player.getPosition(),
                player.getClub().getId(), player.getPrice(), entry.starter());
    }

    private FantasyTeam findOwnTeam(AppUser user, Long seasonId) {
        return fantasyTeamRepository.findByUserIdAndSeasonId(user.getId(), seasonId)
                .orElseThrow(() -> new NotFoundException("You dont have a team in this season"));
    }

    private List<Player> loadValidSquad(List<SquadEntryRequest> entries, Season season) {
        List<Long> playerIds = entries.stream()
                .map(SquadEntryRequest::playerId)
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

        List<SquadPick> picks = entries.stream()
                .map(entry -> toPick(entry, playersById))
                .toList();

        Competition competition = season.getCompetition();
        SquadLimits limits = new SquadLimits(competition.getBudget(), competition.getMaxPerClub());

        List<SquadViolation> violations = SquadRules.check(picks, limits);
        if (!violations.isEmpty()) {
            throw new SquadRuleViolationException(violations);
        }

        return players;
    }

    private Set<SquadSlot> toSlots(List<SquadEntryRequest> entries) {
        return entries.stream()
                .map(entry -> new SquadSlot(entry.playerId(), entry.starter()))
                .collect(Collectors.toSet());
    }

    private void requireOpenGameweek(Season season) {
        Gameweek gameweek = gameweekRepository
                .findFirstBySeasonIdAndStatusOrderByNumberAsc(season.getId(), GameweekStatus.OPEN)
                .orElseThrow(() -> new ConflictException("This season has no open gameweeks"));
        if (!Instant.now(clock).isBefore(gameweek.getDeadline())) {
            throw new ConflictException(
                    "The deadline for gameweek %d has passed. Changes will open for the next gameweek shortly."
                            .formatted(gameweek.getNumber()));
        }
    }
}
