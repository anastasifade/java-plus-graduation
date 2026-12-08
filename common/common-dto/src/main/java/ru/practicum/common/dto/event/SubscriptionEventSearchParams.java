package ru.practicum.common.dto.event;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder(toBuilder = true)
public record SubscriptionEventSearchParams(
        List<Long> authorIds,
        LocalDateTime start,
        LocalDateTime end,
        int from,
        int size
) {
}
