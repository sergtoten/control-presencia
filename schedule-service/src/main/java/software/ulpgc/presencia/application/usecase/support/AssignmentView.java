package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.assignment.Assignment;

public record AssignmentView(String assignmentId, String scheduleId, String personId, String from, String to, String shiftName) {

    public static AssignmentView of(Assignment assignment) {
        return new AssignmentView(assignment.assignmentId(), assignment.scheduleId(), assignment.personId(),
                assignment.from().toString(), assignment.to().toString(), assignment.shift().orElse(null));
    }
}
