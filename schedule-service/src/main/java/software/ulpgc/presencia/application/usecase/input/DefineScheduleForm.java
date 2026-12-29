package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.ScheduleType;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public record DefineScheduleForm(Optional<String> organizationId, Optional<String> name, Optional<ScheduleType> type,
                                 Optional<Set<DayOfWeek>> days, Optional<List<TimeSlot>> slots) {

    public static DefineScheduleForm from(UseCase.Input input, Deserializer<List<String>> daysDeserializer,
                                          Deserializer<List<SlotEntry>> slotsDeserializer) {
        return new DefineScheduleForm(
                OrganizationIdReader.from(input),
                ScheduleNameReader.from(input),
                ScheduleTypeReader.from(input),
                DaysReader.from(input, daysDeserializer),
                SlotsReader.from(input, slotsDeserializer));
    }

    public RequiredInput.Field[] fields() {
        return new RequiredInput.Field[]{
                RequiredInput.field("organizationId", organizationId),
                RequiredInput.field("name", name),
                RequiredInput.field("type", type),
                RequiredInput.field("days", days),
                RequiredInput.field("slots", slots)};
    }

    public Schedule draft() {
        return Schedule.create(name.get(), organizationId.get(), type.get(), slots.get(), days.get());
    }
}
