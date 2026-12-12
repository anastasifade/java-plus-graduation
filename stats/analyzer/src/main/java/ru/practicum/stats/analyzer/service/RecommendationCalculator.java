package ru.practicum.stats.analyzer.service;

import org.springframework.stereotype.Component;
import ru.practicum.common.logging.Loggable;
import ru.practicum.stats.analyzer.dto.CalculationRequest;
import ru.practicum.stats.analyzer.dto.EventScore;

import java.util.List;

@Loggable
@Component
public final class RecommendationCalculator {

    public List<EventScore> calculate(CalculationRequest request) {
        return request.candidateEvents().stream()
                .map(event -> calculate(request, event))
                .toList();
    }

    private EventScore calculate(CalculationRequest request, Long candidate) {
        Double nominator = calculateNominator(request, candidate);
        Double denominator = calculateDenominator(request, candidate);

        if (denominator == 0) {
            return new EventScore(candidate, 0.0);
        }

        return new EventScore(candidate, nominator / denominator);
    }

    private Double calculateNominator(CalculationRequest request, Long candidate) {
        return request.viewedEvents()
                .stream()
                .mapToDouble(event -> getWeightedRating(request, candidate, event))
                .sum();
    }

    private Double getWeightedRating(CalculationRequest request, Long candidate, Long viewed) {
        return request.getSimilarity(candidate, viewed) * request.getViewedEventRating(viewed);
    }

    private Double calculateDenominator(CalculationRequest request, Long candidate) {
        return request.viewedEvents().stream()
                .mapToDouble(event -> getSimilarity(request, candidate, event))
                .sum();
    }

    private Double getSimilarity(CalculationRequest request, Long candidate, Long viewed) {
        return request.getSimilarity(candidate, viewed);
    }

}
