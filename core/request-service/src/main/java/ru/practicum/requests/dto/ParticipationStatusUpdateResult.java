package ru.practicum.requests.dto;

import java.util.Set;

public record EventRequestStatusUpdateResult(
        Set<ParticipationRequestDto> confirmedRequests,
        Set<ParticipationRequestDto> rejectedRequests
) {
}
