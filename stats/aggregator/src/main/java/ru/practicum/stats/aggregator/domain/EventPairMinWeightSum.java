package ru.practicum.stats.aggregator.domain;

public record EventPairMinWeightSum(
        EventId updatedEvent,
        EventId comparedEvent,
        double minWeightSum
) {
}
