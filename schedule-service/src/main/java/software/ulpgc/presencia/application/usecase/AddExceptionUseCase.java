package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleExceptionStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.AddExceptionForm;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.SlotEntry;
import software.ulpgc.presencia.application.usecase.support.ExceptionIdView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleEvents;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.List;
import java.util.Optional;

public class AddExceptionUseCase implements UseCase {

    private final Deserializer<List<SlotEntry>> slotsDeserializer;
    private final Clock clock;
    private final MembershipDirectory directory;
    private final ScheduleExceptionStore exceptions;
    private final EventPublisher publisher;

    public AddExceptionUseCase(Clock clock, MembershipDirectory directory, ScheduleExceptionStore exceptions,
                               EventPublisher publisher, Deserializer<List<SlotEntry>> slotsDeserializer) {
        this.slotsDeserializer = slotsDeserializer;
        this.clock = clock;
        this.directory = directory;
        this.exceptions = exceptions;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        AddExceptionForm form = AddExceptionForm.from(input, slotsDeserializer);
        return validateAndAdd(callerId, form);
    }

    private Output validateAndAdd(Optional<String> callerId, AddExceptionForm form) {
        return RequiredInput.check(callerId, form.fields())
                .orElseGet(() -> ScheduleViolationOutput.guard(() ->
                        addException(callerId.get(), form.draft())));
    }

    private Output addException(String callerId, ScheduleException exception) {
        validateAccess(callerId, exception);
        exceptions.save(exception, callerId);
        return publishAndRespond(callerId, exception);
    }

    private void validateAccess(String callerId, ScheduleException exception) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, exception.organizationId()));
        exception.personId().ifPresent(personId ->
                ScheduleAccessRules.validateAssignee(directory.roleOf(personId, exception.organizationId())));
    }

    private Output publishAndRespond(String callerId, ScheduleException exception) {
        publisher.publish(ScheduleEvents.exceptionAdded(clock.now(), callerId, exception));
        return UseCaseOutput.body(201, new ExceptionIdView(exception.exceptionId()));
    }
}
