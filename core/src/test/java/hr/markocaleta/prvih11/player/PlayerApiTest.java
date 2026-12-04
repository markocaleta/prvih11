package hr.markocaleta.prvih11.player;

import hr.markocaleta.prvih11.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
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
