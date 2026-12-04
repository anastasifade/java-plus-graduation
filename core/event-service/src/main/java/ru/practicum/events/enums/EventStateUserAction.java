package ru.practicum.events.enums;

import lombok.Getter;
import ru.practicum.common.dto.event.EventState;

@Getter
public enum EventStateUserAction {
    SEND_TO_REVIEW(EventState.PENDING),
    CANCEL_REVIEW(EventState.CANCELED);

    private final EventState associatedState;

    EventStateUserAction(EventState associatedState) {
        this.associatedState = associatedState;
    }
}