package ru.practicum.events.enums;

import lombok.Getter;
import ru.practicum.common.dto.event.EventState;

@Getter
public enum EventStateAdminAction {
    PUBLISH_EVENT(EventState.PUBLISHED),
    REJECT_EVENT(EventState.CANCELED);

    private final EventState associatedState;

    EventStateAdminAction(EventState associatedState) {
        this.associatedState = associatedState;
    }
}