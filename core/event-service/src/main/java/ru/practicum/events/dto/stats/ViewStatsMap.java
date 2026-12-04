package ru.practicum.events.dto.stats;

import java.util.Map;

public record ViewStatsMap(Map<Long, Long> statMap) {

    public Long getOrDefault(Long eventId) {
        return statMap.getOrDefault(eventId, 0L);
    }

}
