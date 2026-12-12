package ru.practicum.events.dto.stats;

import java.util.Map;

public record RatingMap(Map<Long, Double> ratingsByEvent) {

    public Double getOrDefault(Long eventId) {
        return ratingsByEvent.getOrDefault(eventId, 0.0);
    }

}
