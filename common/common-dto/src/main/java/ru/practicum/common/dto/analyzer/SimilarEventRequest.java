package ru.practicum.common.dto.analyzer;

public record SimilarEventRequest(
        long userId,
        long eventId,
        int maxResults
) {
}
