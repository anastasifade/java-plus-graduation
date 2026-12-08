package ru.practicum.events.service.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.client.common.user.UserClient;
import ru.practicum.common.dto.event.EventInternalDto;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.dto.event.SubscriptionEventSearchParams;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.dto.event.*;
import ru.practicum.events.enums.EventSort;
import ru.practicum.events.mapper.EventMapper;

import java.util.List;

@Slf4j
@Loggable
@Service
@RequiredArgsConstructor
public class EventOrchestrator {

    private final EventService service;

    private final EventEnricher enricher;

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
                    .sorted((a, b) -> Long.compare(b.views(), a.views()))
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

    public EventFullDto getByInitiator(Long initiatorId, Long eventId) {
        EventFullDto event = service.getByInitiator(initiatorId, eventId);
        return enricher.enrichFull(List.of(event)).getFirst();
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
        return EventMapper.addStats(event, new EventStatistics(0L, 0L));
    }

    public EventFullDto updateByInitiator(Long initiatorId, Long eventId, UpdateEventUserRequest request) {
        EventFullDto event = service.updateByInitiator(initiatorId, eventId, request);
        return enricher.enrichFull(List.of(event)).getFirst();
    }

    public EventFullDto updateByAdmin(Long eventId, UpdateEventAdminRequest request) {
        EventFullDto event = service.updateByAdmin(eventId, request);
        return enricher.enrichFull(List.of(event)).getFirst();
    }

}
