package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "logging.level.org.hibernate.SQL=info",
        "prvih11.scheduling.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Import(TestcontainersConfiguration.class)
class FantasyTeamApiTest {

    private static final List<SquadEntryRequest> VALID_SQUAD = List.of(
            new SquadEntryRequest(1L, true), new SquadEntryRequest(26L, false),
            new SquadEntryRequest(4L, true), new SquadEntryRequest(29L, true),
            new SquadEntryRequest(54L, true), new SquadEntryRequest(79L, true),
            new SquadEntryRequest(104L, false), new SquadEntryRequest(12L, true),
            new SquadEntryRequest(37L, true), new SquadEntryRequest(62L, true),
            new SquadEntryRequest(87L, true), new SquadEntryRequest(112L, false),
            new SquadEntryRequest(70L, true), new SquadEntryRequest(95L, true),
            new SquadEntryRequest(120L, false));

    @Autowired
    MockMvcTester mvc;

    @Autowired
    JsonMapper jsonMapper;

    @Autowired
    FantasyTeamRepository fantasyTeamRepository;

    @BeforeEach
    void deleteTeams() {
        fantasyTeamRepository.deleteAll();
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