package ru.practicum.stats.aggregator.storage;

import org.springframework.stereotype.Component;
import ru.practicum.common.logging.Loggable;
import ru.practicum.stats.aggregator.domain.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Loggable
@Component
public final class UserActionWeightsStorage {

    private final Map<EventId, Map<UserId, Double>> weightsByUserByEvent = new HashMap<>();

    public List<EventWeight> getWeightsForComparedEvents(WeightUpdateRequest request)
    {
        UserId user = request.user();
        EventId updatedEvent = request.event();

        return weightsByUserByEvent.keySet()
                .stream()
                .filter(event ->
                        weightsByUserByEvent.get(event).containsKey(user) && !event.equals(updatedEvent))
                .map(event -> new EventWeight(event, weightsByUserByEvent.get(event).get(user)))
                .toList();
    }

    public WeightUpdateStatus update(WeightUpdateRequest request) {
        return update(request.event(), request.user(), request.actionWeight());
    }

    private WeightUpdateStatus update(EventId event, UserId user, double weight) {
        double oldWeight = get(event, user);
        if (weight <= oldWeight) {
            return new WeightUpdateStatus(oldWeight, oldWeight, 0.0);
        }

        weightsByUserByEvent
                .computeIfAbsent(event, e -> new HashMap<>())
                .put(user, weight);

        double delta = weight - oldWeight;
        return new WeightUpdateStatus(oldWeight, weight, delta);
    }

    private double get(EventId event, UserId user) {
        return weightsByUserByEvent
                .getOrDefault(event, new HashMap<>())
                .getOrDefault(user, 0.0);
    }
}
