package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public record AddExceptionForm(Optional<String> organizationId, Optional<Optional<String>> assigneeId,
                               Optional<LocalDate> date, Optional<List<TimeSlot>> slots) {

    public static AddExceptionForm from(UseCase.Input input, Deserializer<List<SlotEntry>> slotsDeserializer) {
        return new AddExceptionForm(
                OrganizationIdReader.from(input),
                AssigneeIdReader.optionalFrom(input),
                DateReader.from(input),
                SlotsReader.from(input, slotsDeserializer));
    }

    public RequiredInput.Field[] fields() {
        return new RequiredInput.Field[]{
                RequiredInput.field("organizationId", organizationId),
                RequiredInput.field("assigneeId", assigneeId),
                RequiredInput.field("date", date),
                RequiredInput.field("slots", slots)};
    }

    public ScheduleException draft() {
        return ScheduleException.create(organizationId.get(), assigneeId.get(), date.get(), slots.get());
    }
}
