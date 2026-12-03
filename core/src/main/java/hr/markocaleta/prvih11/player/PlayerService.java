package hr.markocaleta.prvih11.player;

import hr.markocaleta.prvih11.common.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private static final List<String> SORTABLE_PROPERTIES = List.of("price", "rating", "lastName", "position");
    private final PlayerRepository playerRepository;

    @Transactional(readOnly = true)
    public Page<PlayerResponse> search(PlayerFilter filter, Pageable pageable) {
        requireSortable(pageable.getSort());
        return playerRepository.findAll(filter.toSpecification(), pageable)
                .map(PlayerResponse::from);
    }

    private static void requireSortable(Sort sort) {
        for (Sort.Order order : sort) {
            if (!SORTABLE_PROPERTIES.contains(order.getProperty())) {
                throw new BadRequestException("Cannot sort by '%s'. Allowed: %s"
                        .formatted(order.getProperty(), SORTABLE_PROPERTIES));
            }
        }
    }
}
