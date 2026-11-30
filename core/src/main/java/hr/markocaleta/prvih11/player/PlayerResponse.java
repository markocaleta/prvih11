package hr.markocaleta.prvih11.player;

import java.math.BigDecimal;

public record PlayerResponse(Long id, String firstName, String lastName,
                             Position position, BigDecimal price, int rating,
                             Long clubId, String clubShortName) {

    public static PlayerResponse from(Player player) {
        return new PlayerResponse(
                player.getId(),
                player.getFirstName(),
                player.getLastName(),
                player.getPosition(),
                player.getPrice(),
                player.getRating(),
                player.getClub().getId(),
                player.getClub().getShortName()
        );
    }
}
