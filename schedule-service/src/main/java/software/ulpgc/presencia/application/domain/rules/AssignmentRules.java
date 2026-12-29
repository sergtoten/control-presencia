package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AssignmentOverlap;
import software.ulpgc.presencia.application.model.assignment.Assignment;

import java.util.List;

public final class AssignmentRules {

    private AssignmentRules() {
    }

    public static void validateNoOverlap(Assignment candidate, List<Assignment> others) {
        if (others.stream().anyMatch(other -> other.overlaps(candidate.from(), candidate.to())))
            throw new AssignmentOverlap();
    }
}
