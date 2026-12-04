package hr.markocaleta.prvih11.player;

import hr.markocaleta.prvih11.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "logging.level.org.hibernate.SQL=info",
        "prvih11.scheduling.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Import(TestcontainersConfiguration.class)
class PlayerApiTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void filtersByPosition() {
        assertThat(mvc.get().uri("/api/players?position=FWD&size=100"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.content[*].position").asArray()
                .containsOnly("FWD");
    }

    @Test
    void rejectsUnknownSortProperty() {
        assertThat(mvc.get().uri("/api/players?sort=nepostojece"))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }
}
