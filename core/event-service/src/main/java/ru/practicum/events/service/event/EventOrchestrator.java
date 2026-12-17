package ru.practicum.events.service.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.client.common.user.UserClient;
import ru.practicum.common.dto.analyzer.EventScore;
import ru.practicum.common.dto.analyzer.RecommendationsRequest;
import ru.practicum.common.dto.event.EventInternalDto;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.dto.event.SubscriptionEventSearchParams;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.common.exception.BadRequestException;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.client.collector.CollectorClientGateway;
import ru.practicum.events.client.request.ParticipationRequestGateway;
import ru.practicum.events.dto.event.*;
import ru.practicum.events.enums.EventSort;
import ru.practicum.events.mapper.EventMapper;
import ru.practicum.stats.client.analyzer.AnalyzerClient;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Loggable
@Service
@RequiredArgsConstructor
public class EventOrchestrator {

    private final EventService service;

    private final EventEnricher enricher;

    private final AnalyzerClient analyzerClient;
    private final CollectorClientGateway collectorClient;
    private final ParticipationRequestGateway requestClient;
    private final UserClient userClient;


    public List<EventShortDto> getAllByInitiator(Long initiatorId, Integer from, Integer size) {
        List<EventShortDto> events = service.getAllByInitiator(initiatorId, from, size);
        return enricher.enrichShort(events);
    }

    public List<EventShortDto> searchPublic(EventSearchParams params) {
        List<EventFullDto> events = service.searchPublic(params);
        List<EventFullDto> enrichedEvents = enricher.enrichFull(events);

        if (params.onlyAvailable()) {
            enrichedEvents = enrichedEvents.stream()
                    .filter(e -> e.participantLimit() == 0 || e.confirmedRequests() < e.participantLimit())
                    .toList();
        }

        if (EventSort.VIEWS.equals(params.sort())) {
            enrichedEvents = enrichedEvents.stream()
                    .sorted((a, b) -> Double.compare(b.rating(), a.rating()))
                    .toList();
        }

        return enrichedEvents.stream()
                .map(EventMapper::fullToShort)
                .toList();
    }

    public List<EventFullDto> searchAdmin(EventAdminSearchParams params) {
        List<EventFullDto> events = service.searchAdmin(params);
        return enricher.enrichFull(events);
    }

    public List<EventShortDto> searchBySubscription(SubscriptionEventSearchParams params) {
        List<EventShortDto> events = service.searchBySubscription(params);
        return enricher.enrichShort(events);
    }

    public List<EventShortDto> getRecommendations(Long userId, Integer limit) {
        validateUser(userId);
        List<Long> recommendedEvents = analyzerClient.getRecommendations(new RecommendationsRequest(userId, limit))
                .stream()
                .map(EventScore::eventId)
                .toList();

        List<EventShortDto> events = service.getAllByIds(recommendedEvents);
        return enricher.enrichShort(events);
    }

    public EventFullDto getByInitiator(Long initiatorId, Long eventId) {
        EventFullDto event = service.getByInitiator(initiatorId, eventId);
        return enricher.enrichFull(List.of(event)).getFirst();
    }

    public EventFullDto getById(Long eventId, Long userId) {
        EventFullDto event = getById(eventId);

        if (userId != null) {
            validateUser(userId);
            collectorClient.saveView(userId, eventId);
        }

        return event;
    }

    public EventFullDto getById(Long eventId) {
        EventFullDto event = service.getById(eventId);

        return enricher.enrichFull(List.of(event)).getFirst();
    }

    public EventInternalDto getInternalDetailsById(Long eventId) {
        return service.getInternalDetailsById(eventId);
    }

    public EventFullDto create(Long initiatorId, NewEventDto dto) {
        UserShortDto initiator = userClient.getById(initiatorId);
        EventFullDto event = service.create(initiator, dto);
        return EventMapper.addStats(event, new EventStatistics(0L, 0.0));
    }

    public EventFullDto updateByInitiator(Long initiatorId, Long eventId, UpdateEventUserRequest request) {
        EventFullDto event = service.updateByInitiator(initiatorId, eventId, request);
        return enricher.enrichFull(List.of(event)).getFirst();
    }

    public EventFullDto updateByAdmin(Long eventId, UpdateEventAdminRequest request) {
        EventFullDto event = service.updateByAdmin(eventId, request);
        return enricher.enrichFull(List.of(event)).getFirst();
    }

    public void like(Long eventId, Long userId) {
        validateUser(userId);
        EventFullDto event = service.getById(eventId);

        if (event.eventDate().isBefore(LocalDateTime.now()) && requestClient.existsConfirmed(userId, eventId)) {
            collectorClient.saveLike(userId, eventId);
        } else {
            log.warn("Unable to save like: user [id={}] has not attended event [id={}, date={}].",
                    userId, eventId, event.eventDate());
            throw new BadRequestException("Cannot like an event user has not attended.");
        }
    }

    /**
     * Calls user client. Throws 404 if user does not exist.
     * @param userId user id
     */
    private void validateUser(Long userId) {
        userClient.getById(userId);
    }


}
