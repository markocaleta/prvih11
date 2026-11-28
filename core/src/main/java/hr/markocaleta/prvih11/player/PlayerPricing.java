package hr.markocaleta.prvih11.player;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PlayerPricing {

    private static final int BASELINE_RATING = 50;
    private static final double MIN_PRICE = 4.0;

    private PlayerPricing() {}

    public static BigDecimal priceFor(Position position, int rating) {

        double bonus = (rating - BASELINE_RATING) / 10.0;

        double price = basePrice(position) + bonus;

        double priceRounded = Math.round(price * 2) / 2.0;

        return BigDecimal.valueOf(Math.max(MIN_PRICE, priceRounded)).setScale(1, RoundingMode.HALF_UP);
    }

    private static double basePrice(Position position) {
        return switch (position) {
            case GK -> 4.0;
            case DEF -> 4.5;
            case MID -> 5.0;
            case FWD -> 5.5;
        };
    }
}
