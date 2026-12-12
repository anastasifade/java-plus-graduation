package ru.practicum.stats.aggregator.storage;

import org.springframework.stereotype.Component;
import ru.practicum.common.logging.Loggable;
import ru.practicum.stats.aggregator.domain.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Loggable
@Component
public final class EventMinWeightSumsStorage {

    private final Map<EventId, Map<EventId, Double>> minWeightSums = new HashMap<>();

    public List<EventPairMinWeightSum> update(EventSimilarityCalculationRequest request) {
        EventId updatedEvent = request.event();
        WeightUpdateStatus updatedEventWeight = request.weightStatus();
        List<EventWeight> comparedEventWeights = request.comparedEventWeights();

        return comparedEventWeights.stream()
                .map(comparedEvent -> sortAndUpdate(updatedEvent, updatedEventWeight, comparedEvent))
                .toList();
    }

    private double get(EventId first, EventId second) {
        return minWeightSums.getOrDefault(first, new HashMap<>())
                .getOrDefault(second, 0.0);
    }

    private EventPairMinWeightSum sortAndUpdate(EventId updatedEvent,
                               WeightUpdateStatus updatedEventWeight,
                               EventWeight comparedEventWithWeight) {

        double delta = getMinWeightDelta(updatedEventWeight, comparedEventWithWeight.weight());

        EventId comparedEvent = comparedEventWithWeight.event();

        EventId first = (updatedEvent.id() < comparedEvent.id()) ? updatedEvent : comparedEvent;
        EventId second = (updatedEvent.equals(first)) ? comparedEvent : updatedEvent;

        double minWeightSum = delta == 0.0 ? get(first, second) : update(first, second, delta);

        return new EventPairMinWeightSum(updatedEvent, comparedEvent, minWeightSum);
    }

    private double update(EventId first, EventId second, double delta) {
        double oldMinWeightSum = get(first, second);
        double updatedMinWeightSum = oldMinWeightSum + delta;
        minWeightSums
                .computeIfAbsent(first, event -> new HashMap<>())
                .put(second, updatedMinWeightSum);

        return updatedMinWeightSum;
    }

    private double getMinWeightDelta(WeightUpdateStatus updatedEventWeights, double comparedEventWeight) {
        double oldMinWeight = Math.min(updatedEventWeights.oldWeight(), comparedEventWeight);
        double newMinWeight = Math.min(updatedEventWeights.newWeight(), comparedEventWeight);

        return newMinWeight - oldMinWeight;
    }

}
