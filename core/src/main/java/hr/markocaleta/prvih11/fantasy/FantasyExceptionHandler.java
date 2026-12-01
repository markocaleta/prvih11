package hr.markocaleta.prvih11.fantasy;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FantasyExceptionHandler {

    @ExceptionHandler(SquadRuleViolationException.class)
    ProblemDetail handleSquadRules(SquadRuleViolationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNPROCESSABLE_CONTENT, "Squad does not satisfy the game rules");
        problem.setProperty("violations", ex.getViolations().stream()
                .map(ViolationResponse::from)
                .toList());
        return problem;
    }
}
