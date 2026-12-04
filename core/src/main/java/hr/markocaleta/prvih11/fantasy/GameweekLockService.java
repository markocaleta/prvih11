package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.competition.Gameweek;
import hr.markocaleta.prvih11.competition.GameweekRepository;
import hr.markocaleta.prvih11.competition.GameweekStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameweekLockService {

    private final GameweekRepository gameweekRepository;
    private final FantasyTeamRepository fantasyTeamRepository;

    @Transactional
    public void lock(Long gameweekId) {
        Gameweek gameweek = gameweekRepository.findWithLockById(gameweekId)
                .orElseThrow(() -> new IllegalStateException("Gameweek not found: " + gameweekId));
        if(gameweek.getStatus() != GameweekStatus.OPEN) {
            return;
        }
        gameweek.lock();
        int rows = fantasyTeamRepository.snapshotLineups(gameweek.getId(), gameweek.getSeason().getId());
        log.info("Locked gameweek {} and saved {} lineup rows", gameweek.getNumber(), rows);
    }
}
