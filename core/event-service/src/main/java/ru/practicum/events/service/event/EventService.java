package ru.practicum.events.service.event;

import ru.practicum.common.dto.event.EventInternalDto;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.dto.event.SubscriptionEventSearchParams;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.events.dto.event.*;

import java.util.List;

public interface EventService {
    List<EventShortDto> getAllByInitiator(Long userId, Integer from, Integer size);

    List<EventFullDto> searchPublic(EventSearchParams params);

    List<EventFullDto> searchAdmin(EventAdminSearchParams params);

    List<EventShortDto> searchBySubscription(SubscriptionEventSearchParams params);

    EventFullDto getByInitiator(Long userId, Long eventId);

    List<EventShortDto> getAllByIds(List<Long> eventIds);

    EventFullDto getById(Long id);

    EventInternalDto getInternalDetailsById(Long id);

    EventFullDto create(UserShortDto initiator, NewEventDto newEventDto);

    EventFullDto updateByInitiator(Long initiatorId, Long eventId, UpdateEventUserRequest request);

    EventFullDto updateByAdmin(Long eventId, UpdateEventAdminRequest request);
}