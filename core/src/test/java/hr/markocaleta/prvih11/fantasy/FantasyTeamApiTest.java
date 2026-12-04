package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.IntegrationTest;
import hr.markocaleta.prvih11.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static hr.markocaleta.prvih11.TestFixtures.VALID_SQUAD;

@IntegrationTest
class FantasyTeamApiTest {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    JsonMapper jsonMapper;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void resetData() {
        TestFixtures.resetFantasyData(jdbc);
    }

    @Test
    void createsValidTeam() {
        assertThat(createTeam(VALID_SQUAD))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .extractingPath("$.squad").asArray().hasSize(15);
    }

    @Test
    void rejectsSecondTeamInSameSeason() {
        assertThat(createTeam(VALID_SQUAD)).hasStatus(HttpStatus.CREATED);

        assertThat(createTeam(VALID_SQUAD)).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void reportsAllRuleViolations() {
        List<SquadEntryRequest> squad = new ArrayList<>(VALID_SQUAD);
        squad.set(1, new SquadEntryRequest(2L, false));
        squad.set(14, new SquadEntryRequest(120L, true));

        assertThat(createTeam(squad))
                .hasStatus(HttpStatus.UNPROCESSABLE_CONTENT)
                .bodyJson()
                .extractingPath("$.violations[*].code").asArray()
                .containsExactlyInAnyOrder("TooManyFromClub", "WrongStarterCount");
    }

    @Test
    void rejectsInvalidRequest() {
        String json = """
                { "seasonId": null, "name": "", "squad": null }
                """;

        assertThat(mvc.post().uri("/api/teams")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .extractingPath("$.errors[*].field").asArray()
                .containsExactlyInAnyOrder("seasonId", "name", "squad");
    }

    @Test
    void updatesSquadAndRejectsStaleVersion() {
        assertThat(createTeam(VALID_SQUAD)).hasStatus(HttpStatus.CREATED);
        List<SquadEntryRequest> newSquad = new ArrayList<>(VALID_SQUAD);
        newSquad.set(14, new SquadEntryRequest(121L, false));

        assertThat(updateSquad(newSquad, 0L))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.version").isEqualTo(1);

        assertThat(updateSquad(newSquad, 0L)).hasStatus(HttpStatus.CONFLICT);
    }

    private MockMvcTester.MockMvcRequestBuilder createTeam(List<SquadEntryRequest> squad) {
        CreateTeamRequest request = new CreateTeamRequest(1L, "Test FC", squad);
        return mvc.post().uri("/api/teams")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request));
    }

    private MockMvcTester.MockMvcRequestBuilder updateSquad(List<SquadEntryRequest> squad, long version) {
        UpdateSquadRequest request = new UpdateSquadRequest(1L, version, squad);
        return mvc.put().uri("/api/teams/me/squad")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request));
    }
}