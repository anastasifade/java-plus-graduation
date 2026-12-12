package ru.practicum.stats.aggregator.domain;

public record WeightUpdateRequest(
        EventId event,
        UserId user,
        double actionWeight
) {
}
