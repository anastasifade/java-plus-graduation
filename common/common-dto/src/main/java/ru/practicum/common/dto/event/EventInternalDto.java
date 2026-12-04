package ru.practicum.common.dto.event;

public record EventInternalDto(
        long id,
        long initiatorId,
        boolean requestModeration,
        int participantLimit,
        EventState state
) {
}
