package ru.practicum.common.dto.stats;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import static ru.practicum.common.core.constants.Format.DATE_TIME_PATTERN;

public record EndpointHit(
        @NotBlank(message = "Service identifier (application name) cannot be blank.")
        String app,
        @NotBlank(message = "Endpoint URI cannot be blank.")
        String uri,
        @NotBlank(message = "User's IP-address cannot be blank.")
        String ip,
        @NotNull(message = "Timestamp cannot be null.")
        @JsonFormat(pattern = DATE_TIME_PATTERN)
        LocalDateTime timestamp
) {
}