package ru.practicum.events.service.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.client.request.ParticipationRequestGateway;
import ru.practicum.events.client.stats.StatsClientGateway;
import ru.practicum.events.dto.event.EventFullDto;
import ru.practicum.events.dto.event.EventStatistics;
import ru.practicum.events.dto.stats.ConfirmedRequestsMap;
import ru.practicum.events.dto.stats.ViewStatsMap;
import ru.practicum.events.mapper.EventMapper;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Loggable
@Service
@RequiredArgsConstructor
public class EventEnricher {

    private final ParticipationRequestGateway requestClient;
    private final StatsClientGateway statsClient;

    public List<EventShortDto> enrichShort(List<EventShortDto> events) {
        List<Long> eventIds = events.stream()
                .map(EventShortDto::id)
                .toList();

        Map<Long, EventStatistics> stats = getEventStats(eventIds);
        return events.stream()
                .map(event -> EventMapper.addStats(event,
                        stats.getOrDefault(event.id(), new EventStatistics(null, 0L))))
                .toList();
    }

    public List<EventFullDto> enrichFull(List<EventFullDto> events) {
        List<Long> eventIds = events.stream()
                .map(EventFullDto::id)
                .toList();

        Map<Long, EventStatistics> stats = getEventStats(eventIds);
        return events.stream()
                .map(event -> EventMapper.addStats(event,
                        stats.getOrDefault(event.id(), new EventStatistics(null, 0L))))
                .toList();
    }

    /**
     * Method orchestrates calls to stat-server and request-service to fetch view count
     * and confirmed participation requests for events.
     * <p>If request service is unavailable, confirmed request count is ignored.
     * <p>If stats server is unavailable, view count defaults to 0.
     */
    private Map<Long, EventStatistics> getEventStats(List<Long> eventIds) {
        ViewStatsMap views = getViewStats(eventIds);
        ConfirmedRequestsMap requests = requestClient.getConfirmedRequestCount(eventIds);

        return requests.isAvailable() ?
                getFullStatistics(eventIds, views, requests) :
                getPartialStatistics(eventIds, views);
    }

    private ViewStatsMap getViewStats(List<Long> eventIds) {
        List<String> uris = eventIds.stream()
                .map(id -> "/events/" + id)
                .toList();

        return statsClient.getStats(uris, true);
    }

    private Map<Long, EventStatistics> getFullStatistics(List<Long> eventIds,
                                                         ViewStatsMap views,
                                                         ConfirmedRequestsMap requests) {
        return eventIds.stream()
                .collect(Collectors.toMap(Function.identity(),
                        id -> new EventStatistics(requests.getOrDefault(id), views.getOrDefault(id))));
    }

    private Map<Long, EventStatistics> getPartialStatistics(List<Long> eventIds, ViewStatsMap views) {
        return eventIds.stream()
                .collect(Collectors.toMap(Function.identity(),
                        id -> new EventStatistics(null, views.getOrDefault(id))));
    }
}
