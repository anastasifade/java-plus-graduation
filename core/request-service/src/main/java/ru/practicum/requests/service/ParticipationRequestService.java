package ru.practicum.requests.service;

import ru.practicum.common.dto.event.EventInternalDto;
import ru.practicum.common.dto.request.ParticipationRequestCount;
import ru.practicum.common.dto.request.RequestStatus;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.requests.dto.ParticipationRequestDto;
import ru.practicum.requests.dto.ParticipationStatusUpdateRequest;
import ru.practicum.requests.dto.ParticipationStatusUpdateResult;

import java.util.List;

public interface ParticipationRequestService {

    List<ParticipationRequestDto> getByRequester(Long userId);

    List<ParticipationRequestDto> getByEvent(Long eventId);

    boolean existsConfirmed(Long requesterId, Long eventId);

    List<ParticipationRequestCount> countAllByEventAndStatus(List<Long> eventIds, RequestStatus status);

    ParticipationRequestDto create(UserShortDto requester, EventInternalDto event);

    ParticipationStatusUpdateResult updateStatus(UserShortDto requester,
                                                 EventInternalDto event,
                                                 ParticipationStatusUpdateRequest dto);

    ParticipationRequestDto cancel(Long userId, Long requestId);
}
