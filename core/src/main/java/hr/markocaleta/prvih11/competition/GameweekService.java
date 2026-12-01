package hr.markocaleta.prvih11.competition;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GameweekService {

    private final GameweekRepository gameweekRepository;
    private final MatchRepository matchRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public GameweekResponse getNext() {
        Gameweek gameweek = gameweekRepository.findFirstByDeadlineAfterOrderByDeadlineAsc(Instant.now(clock))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No upcoming gameweek"));
        List<Match> matches = matchRepository.findByGameweekIdOrderByKickoffAsc(gameweek.getId());
        return GameweekResponse.from(gameweek, matches);
    }
}
