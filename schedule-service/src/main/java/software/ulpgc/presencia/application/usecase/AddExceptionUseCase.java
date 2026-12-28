package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.usecase.support.ExceptionIdView;
import software.ulpgc.presencia.application.usecase.support.ScheduleEvents;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleExceptionStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.SlotEntry;
import software.ulpgc.presencia.application.usecase.input.AssigneeIdReader;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.DateReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.SlotsReader;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


public class AddExceptionUseCase implements UseCase {

    private final Deserializer<List<SlotEntry>> slotsDeserializer;
    private final Clock clock;
    private final MembershipDirectory directory;
    private final ScheduleExceptionStore exceptions;
    private final EventPublisher publisher;

    public AddExceptionUseCase(Clock clock, MembershipDirectory directory, ScheduleExceptionStore exceptions, EventPublisher publisher,
            Deserializer<List<SlotEntry>> slotsDeserializer) {
        this.slotsDeserializer = slotsDeserializer;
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
        Optional<List<TimeSlot>> slots = SlotsReader.from(input, slotsDeserializer);
        return validateAndAdd(callerId, organizationId, assigneeId, date, slots);
    }

    private Output validateAndAdd(Optional<String> callerId, Optional<String> organizationId,
            Optional<Optional<String>> assigneeId, Optional<LocalDate> date, Optional<List<TimeSlot>> slots) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organizationId", organizationId),
                        RequiredInput.field("assigneeId", assigneeId),
                        RequiredInput.field("date", date),
                        RequiredInput.field("slots", slots))
                .orElseGet(() -> ScheduleViolationOutput.guard(() ->
                        add(callerId.get(), ScheduleException.create(organizationId.get(), assigneeId.get(), date.get(), slots.get()))));
    }

    private Output add(String callerId, ScheduleException exception) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, exception.organizationId()));
        exception.personId().ifPresent(personId ->
                ScheduleAccessRules.validateAssignee(directory.roleOf(personId, exception.organizationId())));
        exceptions.save(exception, callerId);
        publisher.publish(ScheduleEvents.exceptionAdded(clock.now(), callerId, exception));
        return UseCaseOutput.body(201, new ExceptionIdView(exception.exceptionId()));
    }
}
