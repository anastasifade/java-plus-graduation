package ru.practicum.stats.aggregator.domain;

public record EventWeight(
        EventId event,
        double weight
) {
}
