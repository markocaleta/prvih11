package hr.markocaleta.prvih11.player;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerPricingTest {

    @ParameterizedTest
    @CsvSource({
            "GK, 50, 4.0",
            "FWD, 90, 9.5",
            "MID, 63, 6.5",
            "MID, 62, 6.0",
            "DEF, 20, 4.0"
    })
    void priceDependsOnPositionAndRating(Position position, int rating, String expected) {
        assertThat(PlayerPricing.priceFor(position, rating)).isEqualByComparingTo(expected);
    }
}
