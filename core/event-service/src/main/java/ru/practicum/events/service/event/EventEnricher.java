package ru.practicum.events.service.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.common.dto.analyzer.EventScore;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.client.request.ParticipationRequestGateway;
import ru.practicum.events.dto.event.EventFullDto;
import ru.practicum.events.dto.event.EventStatistics;
import ru.practicum.events.dto.stats.ConfirmedRequestsMap;
import ru.practicum.events.dto.stats.RatingMap;
import ru.practicum.events.mapper.EventMapper;
import ru.practicum.stats.client.analyzer.AnalyzerClient;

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
    private final AnalyzerClient analyzerClient;

    public List<EventShortDto> enrichShort(List<EventShortDto> events) {
        List<Long> eventIds = events.stream()
                .map(EventShortDto::id)
                .toList();

        Map<Long, EventStatistics> stats = getEventStats(eventIds);
        return events.stream()
                .map(event -> EventMapper.addStats(event,
                        stats.getOrDefault(event.id(), new EventStatistics(null, 0.0))))
                .toList();
    }

    public List<EventFullDto> enrichFull(List<EventFullDto> events) {
        List<Long> eventIds = events.stream()
                .map(EventFullDto::id)
                .toList();

        Map<Long, EventStatistics> stats = getEventStats(eventIds);
        return events.stream()
                .map(event -> EventMapper.addStats(event,
                        stats.getOrDefault(event.id(), new EventStatistics(null, 0.0))))
                .toList();
    }

    /**
     * Method orchestrates calls to analyzer and request-service to fetch event ratings
     * and confirmed participation requests for events.
     * <p>If request service is unavailable, confirmed request count is ignored.
     * <p>If stats server is unavailable, view count defaults to 0.
     */
    private Map<Long, EventStatistics> getEventStats(List<Long> eventIds) {
        RatingMap ratings = getRatings(eventIds);
        ConfirmedRequestsMap requests = requestClient.getConfirmedRequestCount(eventIds);

        return requests.isAvailable() ?
                getFullStatistics(eventIds, ratings, requests) :
                getPartialStatistics(eventIds, ratings);
    }

    private RatingMap getRatings(List<Long> eventIds) {
        Map<Long, Double> ratings = analyzerClient.getRating(eventIds)
                .stream()
                .collect(Collectors.toMap(EventScore::eventId, EventScore::score));

        return new RatingMap(ratings);
    }

    private Map<Long, EventStatistics> getFullStatistics(List<Long> eventIds,
                                                         RatingMap ratings,
                                                         ConfirmedRequestsMap requests) {
        return eventIds.stream()
                .collect(Collectors.toMap(Function.identity(),
                        id -> new EventStatistics(requests.getOrDefault(id), ratings.getOrDefault(id))));
    }

    private Map<Long, EventStatistics> getPartialStatistics(List<Long> eventIds, RatingMap ratings) {
        return eventIds.stream()
                .collect(Collectors.toMap(Function.identity(),
                        id -> new EventStatistics(null, ratings.getOrDefault(id))));
    }
}
