package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.TimeSlot;

public record SlotView(String start, String end, String name) {

    public static SlotView of(TimeSlot slot) {
        return new SlotView(slot.start().toString(), slot.end().toString(), slot.name().orElse(null));
    }
}
