package hr.markocaleta.prvih11.player;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public record PlayerFilter(Position position, Long clubId, BigDecimal maxPrice, Integer minRating) {
    Specification<Player> toSpecification() {
        Specification<Player> specification = Specification.unrestricted();
        if(position != null) {
            specification = specification.and(PlayerSpecifications.hasPosition(position));
        }
        if(clubId != null) {
            specification = specification.and(PlayerSpecifications.inClub(clubId));
        }
        if(maxPrice != null) {
            specification = specification.and(PlayerSpecifications.priceAtMost(maxPrice));
        }
        if(minRating != null) {
            specification = specification.and(PlayerSpecifications.minRating(minRating));
        }
        return specification;
    }
}
