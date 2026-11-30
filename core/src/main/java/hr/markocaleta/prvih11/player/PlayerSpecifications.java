package hr.markocaleta.prvih11.player;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class PlayerSpecifications {

    private PlayerSpecifications() {
    }

    static Specification<Player> hasPosition(Position position) {
        return (root, query, criteriaBuilder)
                -> criteriaBuilder.equal(root.get("position"), position);
    }

    static Specification<Player> inClub(Long clubId) {
        return (root, query, criteriaBuilder)
                -> criteriaBuilder.equal(root.get("club").get("id"), clubId);
    }

    static Specification<Player> priceAtMost(BigDecimal price) {
        return (root, query, criteriaBuilder)
                -> criteriaBuilder.lessThanOrEqualTo(root.get("price"), price);
    }

    static Specification<Player> minRating(int rating) {
        return (root, query, criteriaBuilder)
                -> criteriaBuilder.greaterThanOrEqualTo(root.get("rating"), rating);
    }
}
