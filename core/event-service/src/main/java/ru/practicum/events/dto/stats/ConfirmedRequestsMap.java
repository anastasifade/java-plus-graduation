package ru.practicum.events.dto.stats;

import java.util.Map;

public record ConfirmedRequestsMap(Map<Long, Long> requestsMap) {

    public Long getOrDefault(Long eventId) {
        return requestsMap.getOrDefault(eventId, 0L);
    }

    public boolean isAvailable() {
        return requestsMap != null;
    }

}
