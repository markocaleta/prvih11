package hr.markocaleta.prvih11.competition;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gameweeks")
@RequiredArgsConstructor
public class GameweekController {

    private final GameweekService gameweekService;

    @GetMapping("/next")
    public GameweekResponse getNext() {
        return gameweekService.getNext();
    }
}
