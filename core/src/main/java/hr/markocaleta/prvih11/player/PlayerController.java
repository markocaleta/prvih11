package hr.markocaleta.prvih11.player;

import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    @GetMapping
    public PagedModel<PlayerResponse> search(@ParameterObject PlayerFilter filter,
                                             @ParameterObject @PageableDefault(size = 20, sort = "price", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(playerService.search(filter, pageable));
    }
}
