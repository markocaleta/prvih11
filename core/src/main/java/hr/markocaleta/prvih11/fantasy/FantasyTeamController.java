package hr.markocaleta.prvih11.fantasy;

import jakarta.validation.Valid;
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
    public FantasyTeamResponse create(@Valid @RequestBody CreateTeamRequest request) {
        return fantasyTeamService.create(request);
    }

    @GetMapping("/me")
    public FantasyTeamResponse getMine(@RequestParam Long seasonId) {
        return fantasyTeamService.getMine(seasonId);
    }

    @PutMapping("/me/squad")
    public FantasyTeamResponse updateSquad(@Valid @RequestBody UpdateSquadRequest request) {
        return fantasyTeamService.updateSquad(request);
    }
}
