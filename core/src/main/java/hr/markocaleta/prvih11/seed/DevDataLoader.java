package hr.markocaleta.prvih11.seed;

import hr.markocaleta.prvih11.competition.*;
import hr.markocaleta.prvih11.player.PlayerRepository;
import hr.markocaleta.prvih11.user.AppUser;
import hr.markocaleta.prvih11.user.AppUserRepository;
import hr.markocaleta.prvih11.user.DemoCurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataLoader implements ApplicationRunner {

    private static final long SEED = 42;
    private static final String LEAGUE_NAME = "Fictional League";

    private final CompetitionRepository competitionRepository;
    private final SeasonRepository seasonRepository;
    private final ClubRepository clubRepository;
    private final PlayerRepository playerRepository;
    private final GameweekRepository gameweekRepository;
    private final MatchRepository matchRepository;
    private final Clock clock;
    private final AppUserRepository appUserRepository;

    @Override
    @Transactional
    public void run(@NonNull ApplicationArguments args) {
        createDemoUserIfMissing();

        if (competitionRepository.existsByName(LEAGUE_NAME)) {
            log.info("{} already exists, skipping generation", LEAGUE_NAME);
            return;
        }

        LocalDate firstMatchday = LocalDate.now(clock).with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        GeneratedLeague league = new LeagueGenerator(SEED).generate(firstMatchday);

        competitionRepository.save(league.competition());
        seasonRepository.save(league.season());
        clubRepository.saveAll(league.clubs());
        playerRepository.saveAll(league.players());
        gameweekRepository.saveAll(league.gameweeks());
        matchRepository.saveAll(league.matches());

        log.info("Generated {}: {} clubs, {} players, {} gameweeks, {} matches",
                LEAGUE_NAME, league.clubs().size(), league.players().size(),
                league.gameweeks().size(), league.matches().size());
    }

    private void createDemoUserIfMissing() {
        if(appUserRepository.existsByUsername(DemoCurrentUser.DEMO_USERNAME)) {
            return;
        }
        appUserRepository.save(new AppUser(DemoCurrentUser.DEMO_USERNAME, "{noop}demo"));
        log.info("Created demo user");
    }
}
