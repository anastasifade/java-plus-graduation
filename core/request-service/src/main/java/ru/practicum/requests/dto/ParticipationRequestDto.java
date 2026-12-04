package ru.practicum.requests.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import ru.practicum.common.dto.request.RequestStatus;

import java.time.LocalDateTime;

import static ru.practicum.common.core.constants.Format.DATE_TIME_PATTERN;

public record ParticipationRequestDto(
        Long id,
        Long event,
        Long requester,
        RequestStatus status,
        @JsonFormat(pattern = DATE_TIME_PATTERN)
        LocalDateTime created
) {

}
