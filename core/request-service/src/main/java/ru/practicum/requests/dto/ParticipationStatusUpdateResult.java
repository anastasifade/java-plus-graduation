package ru.practicum.requests.dto;

import java.util.List;

public record ParticipationStatusUpdateResult(
        List<ParticipationRequestDto> confirmedRequests,
        List<ParticipationRequestDto> rejectedRequests
) {
}
