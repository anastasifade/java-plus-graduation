package ru.practicum.events.client.stats;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.common.dto.stats.EndpointHit;
import ru.practicum.common.dto.stats.ViewStats;
import ru.practicum.events.dto.stats.ViewStatsMap;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static ru.practicum.events.constants.ClientConstants.DEFAULT_VIEW_STATS_START_DATE;

@Component
@RequiredArgsConstructor
public class StatsClientGateway {

    private final StatsClient client;

    public ViewStatsMap getStats(List<String> uris) {
        return getStats(uris, false);
    }

    public ViewStatsMap getStats(List<String> uris, boolean unique) {
        return getStats(DEFAULT_VIEW_STATS_START_DATE,
                LocalDateTime.now().plusDays(1),
                uris,
                unique);
    }

    public ViewStatsMap getStats(LocalDateTime start, LocalDateTime end, List<String> uris, boolean unique) {
        Map<Long, Long> statsMap = client.getStats(start, end, uris, unique)
                .stream()
                .collect(Collectors.toMap(stat -> extractEventIdFromUri(stat.uri()), ViewStats::hits));

        return new ViewStatsMap(statsMap);
    }

    public void saveHit(String app, String uri, String ip) {
        EndpointHit hit = new EndpointHit(app, uri, ip, LocalDateTime.now());
        client.saveStat(hit);
    }

    private Long extractEventIdFromUri(String uri) {
        String[] parts = uri.split("/");
        return Long.parseLong(parts[parts.length - 1]);
    }

}
