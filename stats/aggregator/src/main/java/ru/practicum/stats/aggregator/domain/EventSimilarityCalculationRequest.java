package ru.practicum.stats.aggregator.domain;

import java.util.List;

public record EventSimilarityCalculationRequest(
        EventId event,
        List<EventWeight> comparedEventWeights,
        WeightUpdateStatus weightStatus
) {
}
