package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.TimeSlot;

import java.time.LocalDate;
import java.util.List;

public record ExpectedSlotsView(String personId, String date, List<SlotView> slots) {

    public static ExpectedSlotsView of(String personId, LocalDate date, List<TimeSlot> slots) {
        return new ExpectedSlotsView(personId, date.toString(), slots.stream().map(SlotView::of).toList());
    }
}
