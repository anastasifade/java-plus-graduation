package ru.practicum.events.dto.event;

import lombok.Builder;
import ru.practicum.events.enums.EventSort;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record EventSearchParams(
        String text,
        List<Long> categories,
        Boolean paid,
        LocalDateTime rangeStart,
        LocalDateTime rangeEnd,
        Boolean onlyAvailable,
        EventSort sort,
        Integer from,
        Integer size
) {
}
