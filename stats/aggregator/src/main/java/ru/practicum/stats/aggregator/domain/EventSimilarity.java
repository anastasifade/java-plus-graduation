package ru.practicum.stats.aggregator.domain;

public record EventSimilarity(
        EventId eventA,
        EventId eventB,
        double score
) {
}
