package ru.practicum.requests.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import ru.practicum.common.dto.request.RequestStatus;
import ru.practicum.common.validation.ValidUpdateRequestStatus;

import java.util.Set;

public record ParticipationStatusUpdateRequest(
        @NotEmpty(message = "At least one participation request must be provided.")
        Set<@NotNull(message = "Participation request identifier cannot be null.")
                Long> requestIds,

        @ValidUpdateRequestStatus
        RequestStatus status
) {
}
