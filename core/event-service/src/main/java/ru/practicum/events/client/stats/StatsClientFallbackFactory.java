package ru.practicum.events.client.stats;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import ru.practicum.common.dto.stats.EndpointHit;
import ru.practicum.common.dto.stats.ViewStats;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
public class StatsClientFallbackFactory implements FallbackFactory<StatsClient> {
    @Override
    public StatsClient create(Throwable cause) {
        return new StatsClient() {
            @Override
            public List<ViewStats> getStats(LocalDateTime start, LocalDateTime end, List<String> uris, Boolean unique) {
                log.warn("Failed to retrieve view stats. Fallback to 0 hits per uri.");
                return uris.stream()
                        .map(uri -> new ViewStats("event-service", uri, 0L))
                        .toList();
            }

            @Override
            public void saveStat(EndpointHit hit) {
                log.warn("Failed to save endpoint hit.");
            }
        };
    }
}
