package hr.markocaleta.prvih11.fantasy;

import hr.markocaleta.prvih11.fantasy.rules.SquadViolation;
import lombok.Getter;

import java.util.List;

@Getter
public class SquadRuleViolationException extends RuntimeException {

    private final List<SquadViolation> violations;

    public SquadRuleViolationException(List<SquadViolation> violations) {
        super("Squad violates game rules");
        this.violations = violations;
    }
}
