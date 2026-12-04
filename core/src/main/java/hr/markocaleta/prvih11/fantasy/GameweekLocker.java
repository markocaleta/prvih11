package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.competition.Gameweek;
import hr.markocaleta.prvih11.competition.GameweekRepository;
import hr.markocaleta.prvih11.competition.GameweekStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class GameweekLocker {

    private final GameweekRepository gameweekRepository;
    private final Clock clock;
    private final GameweekLockService gameweekLockService;

    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.MINUTES)
    public void lockDueGameweeks() {
        for(Gameweek gameweek : gameweekRepository.findByStatusAndDeadlineLessThanEqual(
                GameweekStatus.OPEN, Instant.now(clock))) {
            gameweekLockService.lock(gameweek.getId());
        }
    }
}
