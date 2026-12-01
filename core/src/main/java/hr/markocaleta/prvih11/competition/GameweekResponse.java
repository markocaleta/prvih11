package hr.markocaleta.prvih11.competition;

import java.time.Instant;
import java.util.List;

public record GameweekResponse(Long id, int number, Instant deadline,
                               GameweekStatus status, List<MatchResponse> matches) {

    public static GameweekResponse from(Gameweek gameweek, List<Match> matches) {
        return new GameweekResponse(
                gameweek.getId(),
                gameweek.getNumber(),
                gameweek.getDeadline(),
                gameweek.getStatus(),
                matches.stream().map(MatchResponse::from).toList()
        );
    }
}
