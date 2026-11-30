package hr.markocaleta.prvih11.player;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;

    @Transactional(readOnly = true)
    public Page<PlayerResponse> search(PlayerFilter filter, Pageable pageable) {
        return playerRepository.findAll(filter.toSpecification(), pageable)
                .map(PlayerResponse::from);
    }
}
