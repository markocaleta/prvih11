package hr.markocaleta.prvih11.fantasy;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class FantasyTeamController {

    private final FantasyTeamService fantasyTeamService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FantasyTeamResponse create(@RequestBody CreateTeamRequest request) {
        return fantasyTeamService.create(request);
    }
}
