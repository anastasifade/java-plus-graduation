package ru.practicum.events.dto.event;

public record EventStatistics(
        Long confirmedRequests,
        Double rating
) {
}
