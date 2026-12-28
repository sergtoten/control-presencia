package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.usecase.support.ScheduleEvents;
import software.ulpgc.presencia.application.usecase.support.ScheduleIdView;
import software.ulpgc.presencia.application.domain.exception.DuplicateScheduleName;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.domain.rules.ScheduleRules;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.ScheduleType;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.SlotEntry;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.DaysReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.ScheduleNameReader;
import software.ulpgc.presencia.application.usecase.input.ScheduleTypeReader;
import software.ulpgc.presencia.application.usecase.input.SlotsReader;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.Set;


public class DefineScheduleUseCase implements UseCase {

    private final Deserializer<List<SlotEntry>> slotsDeserializer;
    private final Deserializer<List<String>> daysDeserializer;
    private final Clock clock;
    private final MembershipDirectory directory;
    private final ScheduleStore schedules;
    private final EventPublisher publisher;

    public DefineScheduleUseCase(Clock clock, MembershipDirectory directory, ScheduleStore schedules, EventPublisher publisher,
            Deserializer<List<String>> daysDeserializer,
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
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> name = ScheduleNameReader.from(input);
        Optional<ScheduleType> type = ScheduleTypeReader.from(input);
        Optional<Set<DayOfWeek>> days = DaysReader.from(input, daysDeserializer);
        Optional<List<TimeSlot>> slots = SlotsReader.from(input, slotsDeserializer);
        return validateAndDefine(callerId, organizationId, name, type, days, slots);
    }

    private Output validateAndDefine(Optional<String> callerId, Optional<String> organizationId, Optional<String> name,
            Optional<ScheduleType> type, Optional<Set<DayOfWeek>> days, Optional<List<TimeSlot>> slots) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organizationId", organizationId),
                        RequiredInput.field("name", name),
                        RequiredInput.field("type", type),
                        RequiredInput.field("days", days),
                        RequiredInput.field("slots", slots))
                .orElseGet(() -> ScheduleViolationOutput.guard(() ->
                        define(callerId.get(), Schedule.create(name.get(), organizationId.get(), type.get(), slots.get(), days.get()))));
    }

    private Output define(String callerId, Schedule schedule) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, schedule.organizationId()));
        ScheduleRules.of(schedule.type()).validateSlots(schedule.slots(), schedule.days());
        if (!schedules.save(schedule, callerId)) throw new DuplicateScheduleName();
        publisher.publish(ScheduleEvents.defined(clock.now(), callerId, schedule));
        return UseCaseOutput.body(201, new ScheduleIdView(schedule.scheduleId()));
    }
}
