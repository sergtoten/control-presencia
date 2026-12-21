package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.domain.rules.AssignmentRules;
import software.ulpgc.presencia.application.model.assignment.Assignment;

public record AssignmentView(String assignmentId, String scheduleId, String personId, String from, String to, String shiftName) {

    public static AssignmentView of(Assignment assignment) {
        AssignmentRules.Range range = AssignmentRules.rangeOf(assignment);
        return new AssignmentView(assignment.assignmentId(), assignment.scheduleId(), assignment.personId(),
                range.from().toString(), range.to().toString(), AssignmentRules.shiftOf(assignment).orElse(null));
    }
}
