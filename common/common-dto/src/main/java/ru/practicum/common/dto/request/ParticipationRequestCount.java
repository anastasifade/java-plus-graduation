package ru.practicum.common.dto.request;

public record ParticipationRequestCount(
        Long eventId,
        Long confirmedRequests
) {
}
