package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.ExceptionNotFound;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleExceptionStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.ExceptionIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.support.ExceptionIdView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleEvents;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.Optional;

public class DeleteExceptionUseCase implements UseCase {

    private final Clock clock;
    private final MembershipDirectory directory;
    private final ScheduleExceptionStore exceptions;
    private final EventPublisher publisher;

    public DeleteExceptionUseCase(Clock clock, MembershipDirectory directory, ScheduleExceptionStore exceptions,
                                  EventPublisher publisher) {
        this.clock = clock;
        this.directory = directory;
        this.exceptions = exceptions;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> exceptionId = ExceptionIdReader.from(input);
        return validateAndDelete(callerId, organizationId, exceptionId);
    }

    private Output validateAndDelete(Optional<String> callerId, Optional<String> organizationId,
            Optional<String> exceptionId) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organizationId", organizationId),
                        RequiredInput.field("exceptionId", exceptionId))
                .orElseGet(() -> ScheduleViolationOutput.guard(() ->
                        deleteException(callerId.get(), organizationId.get(), exceptionId.get())));
    }

    private Output deleteException(String callerId, String organizationId, String exceptionId) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, organizationId));
        ScheduleException exception = findException(organizationId, exceptionId);
        exceptions.delete(exceptionId);
        return publishAndRespond(callerId, exception);
    }

    private ScheduleException findException(String organizationId, String exceptionId) {
        return exceptions.findBy(exceptionId)
                .filter(found -> found.organizationId().equals(organizationId))
                .orElseThrow(ExceptionNotFound::new);
    }

    private Output publishAndRespond(String callerId, ScheduleException exception) {
        publisher.publish(ScheduleEvents.exceptionRemoved(clock.now(), callerId, exception));
        return UseCaseOutput.body(200, new ExceptionIdView(exception.exceptionId()));
    }
}
