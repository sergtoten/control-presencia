package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.DuplicateScheduleName;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.domain.rules.ScheduleRules;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.DefineScheduleForm;
import software.ulpgc.presencia.application.usecase.input.SlotEntry;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleEvents;
import software.ulpgc.presencia.application.usecase.support.ScheduleIdView;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.List;
import java.util.Optional;

public class DefineScheduleUseCase implements UseCase {

    private final Deserializer<List<SlotEntry>> slotsDeserializer;
    private final Deserializer<List<String>> daysDeserializer;
    private final Clock clock;
    private final MembershipDirectory directory;
    private final ScheduleStore schedules;
    private final EventPublisher publisher;

    public DefineScheduleUseCase(Clock clock, MembershipDirectory directory, ScheduleStore schedules,
                                 EventPublisher publisher, Deserializer<List<String>> daysDeserializer,
                                 Deserializer<List<SlotEntry>> slotsDeserializer) {
        this.slotsDeserializer = slotsDeserializer;
        this.daysDeserializer = daysDeserializer;
        this.clock = clock;
        this.directory = directory;
        this.schedules = schedules;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        DefineScheduleForm form = DefineScheduleForm.from(input, daysDeserializer, slotsDeserializer);
        return validateAndDefine(callerId, form);
    }

    private Output validateAndDefine(Optional<String> callerId, DefineScheduleForm form) {
        return RequiredInput.check(callerId, form.fields())
                .orElseGet(() -> ScheduleViolationOutput.guard(() ->
                        defineSchedule(callerId.get(), form.draft())));
    }

    private Output defineSchedule(String callerId, Schedule schedule) {
        validateDefinition(callerId, schedule);
        if (!schedules.save(schedule, callerId)) throw new DuplicateScheduleName();
        return publishAndRespond(callerId, schedule);
    }

    private void validateDefinition(String callerId, Schedule schedule) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, schedule.organizationId()));
        ScheduleRules.of(schedule.type()).validateSlots(schedule.slots(), schedule.days());
    }

    private Output publishAndRespond(String callerId, Schedule schedule) {
        publisher.publish(ScheduleEvents.defined(clock.now(), callerId, schedule));
        return UseCaseOutput.body(201, new ScheduleIdView(schedule.scheduleId()));
    }
}
