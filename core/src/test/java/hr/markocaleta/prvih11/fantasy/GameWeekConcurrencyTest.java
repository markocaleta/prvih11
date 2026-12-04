package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.IntegrationTest;
import hr.markocaleta.prvih11.TestFixtures;
import hr.markocaleta.prvih11.common.ConflictException;
import hr.markocaleta.prvih11.competition.GameweekRepository;
import hr.markocaleta.prvih11.competition.GameweekStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;

import static hr.markocaleta.prvih11.TestFixtures.SEASON_ID;
import static hr.markocaleta.prvih11.TestFixtures.VALID_SQUAD;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@IntegrationTest
class GameweekConcurrencyTest {

    @Autowired
    FantasyTeamService fantasyTeamService;

    @Autowired
    GameweekLockService gameweekLockService;

    @Autowired
    GameweekRepository gameweekRepository;

    @Autowired
    TransactionTemplate transactionTemplate;

    @Autowired
    JdbcTemplate jdbc;

    private long gameweekId;

    @BeforeEach
    void setUp() {
        TestFixtures.resetFantasyData(jdbc);
        gameweekId = jdbc.queryForObject(
                "select id from gameweek where season_id = ? and number = 1", Long.class, SEASON_ID);
        fantasyTeamService.create(new CreateTeamRequest(SEASON_ID, "Race FC", VALID_SQUAD));
    }

    @RepeatedTest(20)
    void concurrentSquadUpdatesLetExactlyOneWin() throws Exception {
        List<SquadEntryRequest> squadA = replace(VALID_SQUAD, 14, new SquadEntryRequest(121L, false));
        List<SquadEntryRequest> squadB = replace(VALID_SQUAD, 11, new SquadEntryRequest(113L, false));
        CountDownLatch start = new CountDownLatch(1);

        String outcomeA;
        String outcomeB;
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<String> futureA = executor.submit(() -> {
                start.await();
                return attemptUpdate(squadA);
            });
            Future<String> futureB = executor.submit(() -> {
                start.await();
                return attemptUpdate(squadB);
            });
            start.countDown();
            outcomeA = futureA.get(10, SECONDS);
            outcomeB = futureB.get(10, SECONDS);
        }

        assertThat(List.of(outcomeA, outcomeB)).containsExactlyInAnyOrder("OK", "CONFLICT");

        List<SquadEntryRequest> winner = outcomeA.equals("OK") ? squadA : squadB;
        FantasyTeamResponse team = fantasyTeamService.getMine(SEASON_ID);
        assertThat(team.version()).isEqualTo(1);
        assertThat(team.squad())
                .extracting(entry -> entry.player().id())
                .containsExactlyInAnyOrderElementsOf(winner.stream().map(SquadEntryRequest::playerId).toList());
    }

    @Test
    void lockingWaitsForOngoingSquadChange() throws Exception {
        CountDownLatch shareLockTaken = new CountDownLatch(1);
        CountDownLatch finishChange = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<?> change = executor.submit(() -> transactionTemplate.executeWithoutResult(status -> {
                gameweekRepository.findFirstBySeasonIdAndStatusOrderByNumberAsc(SEASON_ID, GameweekStatus.OPEN);
                shareLockTaken.countDown();
                await(finishChange);
            }));
            assertThat(shareLockTaken.await(5, SECONDS)).isTrue();

            Future<?> lock = executor.submit(() -> gameweekLockService.lock(gameweekId));
            assertThatThrownBy(() -> lock.get(500, MILLISECONDS)).isInstanceOf(TimeoutException.class);

            finishChange.countDown();
            change.get(5, SECONDS);
            lock.get(5, SECONDS);
        }

        assertThat(gameweekStatus()).isEqualTo("LOCKED");
    }

    @Test
    void rejectsSquadChangeAfterDeadline() {
        jdbc.update("update gameweek set deadline = now() - interval '1 minute' where id = ?", gameweekId);

        assertThatThrownBy(() -> fantasyTeamService.updateSquad(new UpdateSquadRequest(SEASON_ID, 0L, VALID_SQUAD)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("deadline");
    }

    @Test
    void lockingTwiceSnapshotsOnlyOnce() {
        gameweekLockService.lock(gameweekId);
        gameweekLockService.lock(gameweekId);

        assertThat(gameweekStatus()).isEqualTo("LOCKED");
        assertThat(jdbc.queryForObject(
                "select count(*) from gameweek_lineup where gameweek_id = ?", Integer.class, gameweekId))
                .isEqualTo(15);
    }

    private String attemptUpdate(List<SquadEntryRequest> squad) {
        try {
            fantasyTeamService.updateSquad(new UpdateSquadRequest(SEASON_ID, 0L, squad));
            return "OK";
        } catch (ConflictException | ObjectOptimisticLockingFailureException e) {
            return "CONFLICT";
        }
    }

    private String gameweekStatus() {
        return jdbc.queryForObject("select status from gameweek where id = ?", String.class, gameweekId);
    }

    private static List<SquadEntryRequest> replace(List<SquadEntryRequest> squad, int index, SquadEntryRequest entry) {
        List<SquadEntryRequest> copy = new ArrayList<>(squad);
        copy.set(index, entry);
        return copy;
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(5, SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}