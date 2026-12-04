package ru.practicum.requests.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.common.dto.event.EventInternalDto;
import ru.practicum.common.dto.request.RequestStatus;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.requests.dto.ParticipationRequestDto;
import ru.practicum.requests.model.ParticipationRequest;

import java.time.LocalDateTime;

@UtilityClass
public class ParticipationRequestMapper {

    public ParticipationRequestDto toDto(ParticipationRequest request) {
        return new ParticipationRequestDto(request.getId(),
                request.getEventId(),
                request.getRequesterId(),
                request.getStatus(),
                request.getCreated());
    }

    public ParticipationRequest toRequest(UserShortDto requester, EventInternalDto event) {
        RequestStatus status = (!event.requestModeration() || event.participantLimit() == 0) ?
                RequestStatus.CONFIRMED : RequestStatus.PENDING;

        ParticipationRequest request = new ParticipationRequest();

        request.setCreated(LocalDateTime.now());
        request.setRequesterId(requester.id());
        request.setEventId(event.id());
        request.setStatus(status);

        return request;
    }
}
