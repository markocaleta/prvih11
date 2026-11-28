package hr.markocaleta.prvih11.player;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerPricingTest {

    @ParameterizedTest
    @CsvSource({
            "GK, 60, 4.0",
            "FWD, 85, 10.5",
            "MID, 66, 6.0",
            "MID, 67, 6.5",
            "DEF, 50, 4.0"
    })
    void priceDependsOnPositionAndRating(Position position, int rating, String expected) {
        assertThat(PlayerPricing.priceFor(position, rating)).isEqualByComparingTo(expected);
    }
}
