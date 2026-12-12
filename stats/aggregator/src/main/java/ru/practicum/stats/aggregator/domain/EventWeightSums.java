package ru.practicum.stats.aggregator.domain;

import java.util.Map;

public record EventWeightSums(
        Map<EventId, Double> eventWeightSums
) {
    public double get(EventId event) {
        return eventWeightSums.getOrDefault(event, 0.0);
    }
}
