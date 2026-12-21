package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.ExceptionNotFound;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.model.event.ExceptionRemoved;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleExceptionStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.ExceptionIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static software.ulpgc.presencia.application.usecase.support.RequiredInput.field;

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
        Optional<Output> invalid = RequiredInput.check(callerId,
                field("organizationId", organizationId), field("exceptionId", exceptionId));
        return invalid.orElseGet(() -> ScheduleViolationOutput.guard(
                () -> delete(callerId.get(), organizationId.get(), exceptionId.get())));
    }

    private Output delete(String callerId, String organizationId, String exceptionId) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, organizationId));
        ScheduleException exception = exceptions.findBy(exceptionId)
                .filter(found -> found.organizationId().equals(organizationId))
                .orElseThrow(ExceptionNotFound::new);
        exceptions.delete(exceptionId);
        publisher.publish(removed(callerId, exception));
        return UseCaseOutput.body(200, Map.of("exceptionId", exceptionId));
    }

    private ExceptionRemoved removed(String callerId, ScheduleException exception) {
        return new ExceptionRemoved(UUID.randomUUID().toString(), clock.now(), callerId, exception.organizationId(),
                exception.exceptionId(), exception.personId(), exception.date());
    }
}
