package ru.practicum.stats.aggregator.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.common.logging.Loggable;
import ru.practicum.stats.aggregator.domain.*;
import ru.practicum.stats.aggregator.storage.EventMinWeightSumsStorage;
import ru.practicum.stats.aggregator.storage.EventWeightsSumStorage;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Loggable
@Component
@RequiredArgsConstructor
public class EventSimilarityCalculator {

    private final EventWeightsSumStorage eventWeightSums;
    private final EventMinWeightSumsStorage eventPairsMinWeightSums;

    public List<EventSimilarity> calculate(EventSimilarityCalculationRequest request) {
        Map<EventId, Double> numeratorValuesByEvent = calculateNumerators(request);
        Map<EventId, Double> denominatorValuesByEvent = calculateDenominators(request);

        return request.comparedEventWeights()
                .stream()
                .map(EventWeight::event)
                .map(event -> new EventSimilarity(
                        new EventId(Math.min(request.event().id(), event.id())),
                        new EventId(Math.max(request.event().id(), event.id())),
                        calculateSimilarity(numeratorValuesByEvent.getOrDefault(event, 0.0),
                                denominatorValuesByEvent.getOrDefault(event, 0.0))))
                .toList();
    }

    public Map<EventId, Double> calculateNumerators(EventSimilarityCalculationRequest request) {
        return eventPairsMinWeightSums.update(request)
                .stream()
                .collect(Collectors.toMap(EventPairMinWeightSum::comparedEvent, EventPairMinWeightSum::minWeightSum));
    }

    private Map<EventId, Double> calculateDenominators(EventSimilarityCalculationRequest request) {
        List<EventId> events = request.comparedEventWeights()
                .stream()
                .map(EventWeight::event)
                .toList();

        double updatedEventWeightSum = eventWeightSums.updateWeightSum(request);
        EventWeightSums comparedEventsWeightSums = eventWeightSums.getWeightSums(events);

        return events.stream()
                .collect(Collectors.toMap(Function.identity(), event ->
                        calculateDenominator(updatedEventWeightSum, comparedEventsWeightSums.get(event))));
    }

    private double calculateDenominator(double weightSumA, double weightSumB) {
        return Math.sqrt(weightSumA) * Math.sqrt(weightSumB);
    }

    private double calculateSimilarity(double numerator, double denominator) {
        if (denominator == 0.0) {
            return 0.0;
        }

        return numerator / denominator;
    }

}
