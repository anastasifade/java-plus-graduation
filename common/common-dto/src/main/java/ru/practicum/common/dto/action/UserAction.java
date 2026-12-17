package ru.practicum.common.dto.action;

import java.time.Instant;

public record UserAction(
        Long userId,
        Long eventId,
        ActionType type,
        Instant timestamp
) {
}
