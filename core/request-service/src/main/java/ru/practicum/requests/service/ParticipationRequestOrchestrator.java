package ru.practicum.requests.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.client.common.user.UserClient;
import ru.practicum.common.dto.action.ActionType;
import ru.practicum.common.dto.action.UserAction;
import ru.practicum.common.dto.event.EventInternalDto;
import ru.practicum.common.dto.request.ParticipationRequestCount;
import ru.practicum.common.dto.request.RequestStatus;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.common.exception.NotFoundException;
import ru.practicum.common.logging.Loggable;
import ru.practicum.requests.client.EventClient;
import ru.practicum.requests.dto.ParticipationRequestDto;
import ru.practicum.requests.dto.ParticipationStatusUpdateRequest;
import ru.practicum.requests.dto.ParticipationStatusUpdateResult;
import ru.practicum.stats.client.collector.CollectorClient;

import java.time.Instant;
import java.util.List;

@Slf4j
@Loggable
@Service
@RequiredArgsConstructor
public class ParticipationRequestOrchestrator {

    private final CollectorClient collectorClient;
    private final EventClient eventClient;
    private final UserClient userClient;

    private final ParticipationRequestService service;

    public List<ParticipationRequestDto> getByRequester(Long requesterId) {
        validateUser(requesterId);
        return service.getByRequester(requesterId);
    }

    public List<ParticipationRequestDto> getByEvent(Long initiatorId, Long eventId) {
        EventInternalDto event = getEvent(eventId);
        UserShortDto initiator = getUser(initiatorId);

        if (!initiator.id().equals(event.initiatorId())) {
            throw new NotFoundException(String.format("Event [id=%d] by initiator [id=%d] not found.",
                    eventId, initiatorId));
        }

        return service.getByEvent(eventId);
    }

    public List<ParticipationRequestCount> countAllByEventAndStatus(List<Long> eventIds, RequestStatus status) {
        return service.countAllByEventAndStatus(eventIds, status);
    }

    public boolean existsConfirmed(Long requesterId, Long eventId) {
        return service.existsConfirmed(requesterId, eventId);
    }

    public ParticipationRequestDto create(Long requesterId, Long eventId) {
        UserShortDto requester = getUser(requesterId);
        EventInternalDto event = getEvent(eventId);
        ParticipationRequestDto dto = service.create(requester, event);

        saveAction(requesterId, eventId);
        return dto;
    }

    public ParticipationStatusUpdateResult updateStatus(Long requesterId,
                                                        Long eventId,
                                                        ParticipationStatusUpdateRequest dto) {
        UserShortDto requester = getUser(requesterId);
        EventInternalDto event = getEvent(eventId);
        return service.updateStatus(requester, event, dto);
    }

    public ParticipationRequestDto cancel(Long userId, Long requestId) {
        validateUser(userId);
        return service.cancel(userId, requestId);
    }

    /**
     * Validates existence of user under provided id: NotFoundException is thrown if no user is found.
     * Ignores the result of client call.
     */
    private void validateUser(Long userId) {
        getUser(userId);
    }

    /**
     * Returns user details. Throws NotFoundException if user does not exist.
     *
     * @param userId - user id
     */
    private UserShortDto getUser(Long userId) {
        return userClient.getById(userId);
    }

    private EventInternalDto getEvent(Long eventId) {
        return eventClient.getEventDetails(eventId);
    }

    private void saveAction(Long userId, Long eventId) {
        try {
            collectorClient.registerAction(new UserAction(
                    userId,
                    eventId,
                    ActionType.ACTION_REGISTER,
                    Instant.now()
            ));
        } catch (Exception e) {
            log.error("Failed to save event participation information to stats: {}.", e.getMessage(), e);
        }
    }
}
