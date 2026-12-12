package ru.practicum.stats.aggregator.storage;

import org.springframework.stereotype.Component;
import ru.practicum.common.logging.Loggable;
import ru.practicum.stats.aggregator.domain.EventId;
import ru.practicum.stats.aggregator.domain.EventSimilarityCalculationRequest;
import ru.practicum.stats.aggregator.domain.EventWeightSums;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Loggable
@Component
public final class EventWeightsSumStorage {

    private final Map<EventId, Double> weightSums = new HashMap<>();

    public EventWeightSums getWeightSums(List<EventId> events) {
        Map<EventId, Double> eventWeightSums = events.stream()
                .collect(Collectors.toMap(Function.identity(), this::get));
        return new EventWeightSums(eventWeightSums);
    }

    private double get(EventId eventId) {
        return weightSums.getOrDefault(eventId, 0.0);
    }

    public double updateWeightSum(EventSimilarityCalculationRequest request) {
        return update(request.event(), request.weightStatus().delta());
    }

    private double update(EventId eventId, double delta) {
        double old = weightSums.getOrDefault(eventId, 0.0);
        double updated = old + delta;
        weightSums.put(eventId, updated);

        return updated;
    }

}
