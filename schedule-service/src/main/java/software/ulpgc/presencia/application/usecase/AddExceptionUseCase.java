package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.event.ExceptionAdded;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleExceptionStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.AssigneeIdReader;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.DateReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.SlotsReader;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static software.ulpgc.presencia.application.usecase.support.RequiredInput.field;

public class AddExceptionUseCase implements UseCase {

    private final Clock clock;
    private final MembershipDirectory directory;
    private final ScheduleExceptionStore exceptions;
    private final EventPublisher publisher;

    public AddExceptionUseCase(Clock clock, MembershipDirectory directory, ScheduleExceptionStore exceptions, EventPublisher publisher) {
        this.clock = clock;
        this.directory = directory;
        this.exceptions = exceptions;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<Optional<String>> assigneeId = AssigneeIdReader.optionalFrom(input);
        Optional<LocalDate> date = DateReader.from(input);
        Optional<List<TimeSlot>> slots = SlotsReader.from(input);
        Optional<Output> invalid = RequiredInput.check(callerId,
                field("organizationId", organizationId), field("assigneeId", assigneeId),
                field("date", date), field("slots", slots));
        return invalid.orElseGet(() -> ScheduleViolationOutput.guard(() -> add(callerId.get(),
                ScheduleException.create(organizationId.get(), assigneeId.get(), date.get(), slots.get()))));
    }

    private Output add(String callerId, ScheduleException exception) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, exception.organizationId()));
        exception.personId().ifPresent(personId ->
                ScheduleAccessRules.validateAssignee(directory.roleOf(personId, exception.organizationId())));
        exceptions.save(exception, callerId);
        publisher.publish(added(callerId, exception));
        return UseCaseOutput.body(201, Map.of("exceptionId", exception.exceptionId()));
    }

    private ExceptionAdded added(String callerId, ScheduleException exception) {
        return new ExceptionAdded(UUID.randomUUID().toString(), clock.now(), callerId, exception.organizationId(),
                exception.exceptionId(), exception.personId(), exception.date());
    }
}
