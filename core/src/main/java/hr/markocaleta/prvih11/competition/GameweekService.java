package hr.markocaleta.prvih11.competition;

import hr.markocaleta.prvih11.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GameweekService {

    private final GameweekRepository gameweekRepository;
    private final MatchRepository matchRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public GameweekResponse getNext() {
        Gameweek gameweek = gameweekRepository.findFirstByDeadlineAfterOrderByDeadlineAsc(Instant.now(clock))
                .orElseThrow(() -> new NotFoundException("No upcoming gameweek"));
        List<Match> matches = matchRepository.findByGameweekIdOrderByKickoffAsc(gameweek.getId());
        return GameweekResponse.from(gameweek, matches);
    }
}
