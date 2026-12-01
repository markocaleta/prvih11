package hr.markocaleta.prvih11.competition;

import java.time.Instant;

public record MatchResponse(Long id, ClubResponse homeClub, ClubResponse awayClub,
                            Instant kickoff, MatchStatus status, Integer homeGoals, Integer awayGoals) {

    public static MatchResponse from(Match match) {
        return new MatchResponse(
                match.getId(),
                ClubResponse.from(match.getHomeClub()),
                ClubResponse.from(match.getAwayClub()),
                match.getKickoff(),
                match.getStatus(),
                match.getHomeGoals(),
                match.getAwayGoals()
        );
    }
}
