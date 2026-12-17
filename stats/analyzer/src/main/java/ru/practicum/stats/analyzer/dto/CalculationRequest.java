package ru.practicum.stats.analyzer.dto;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public record CalculationRequest(
        Map<Long, Double> viewedEventRatings,
        Map<Long, Map<Long, Double>> similarityScoresByCandidateEvent,
        Set<Long> candidateEvents,
        Set<Long> viewedEvents
) {
    public Double getSimilarity(Long candidate, Long viewed) {
        return similarityScoresByCandidateEvent.getOrDefault(candidate, new HashMap<>())
                .getOrDefault(viewed, 0.0);
    }

    public Double getViewedEventRating(Long viewed) {
        return viewedEventRatings.getOrDefault(viewed, 0.0);
    }
}
