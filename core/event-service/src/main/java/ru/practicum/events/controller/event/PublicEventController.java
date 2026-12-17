package ru.practicum.events.controller.event;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.exception.BadRequestException;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.dto.event.EventFullDto;
import ru.practicum.events.dto.event.EventSearchParams;
import ru.practicum.events.enums.EventSort;
import ru.practicum.events.service.event.EventOrchestrator;

import java.time.LocalDateTime;
import java.util.List;

import static ru.practicum.common.core.constants.Format.DATE_TIME_PATTERN;
import static ru.practicum.common.core.constants.HeaderConstants.X_EWM_USER_ID;

@Loggable
@Validated
@RestController
@RequestMapping(path = "/events")
@RequiredArgsConstructor
public class PublicEventController {

    private final EventOrchestrator eventOrchestrator;

    @GetMapping
    public List<EventShortDto> getAllEvents(
            @RequestParam(required = false) String text,
            @RequestParam(required = false) List<Long> categories,
            @RequestParam(required = false) Boolean paid,

            @RequestParam(required = false)
            @DateTimeFormat(pattern = DATE_TIME_PATTERN)
            LocalDateTime rangeStart,

            @RequestParam(required = false)
            @DateTimeFormat(pattern = DATE_TIME_PATTERN)
            LocalDateTime rangeEnd,

            @RequestParam(defaultValue = "false") Boolean onlyAvailable,
            @RequestParam(required = false) EventSort sort,
            @RequestParam(defaultValue = "0") @PositiveOrZero Integer from,
            @RequestParam(defaultValue = "10") @Positive Integer size
    ) {
        if (rangeStart != null && rangeEnd != null && rangeStart.isAfter(rangeEnd)) {
            throw new BadRequestException("rangeStart must be before rangeEnd");
        }

        EventSearchParams params = EventSearchParams.builder()
                .text(text)
                .categories(categories)
                .paid(paid)
                .rangeStart(rangeStart)
                .rangeEnd(rangeEnd)
                .onlyAvailable(onlyAvailable)
                .sort(sort)
                .from(from)
                .size(size)
                .build();

        return eventOrchestrator.searchPublic(params);
    }

    @GetMapping("/recommendations")
    public List<EventShortDto> getRecommendations(@RequestHeader(X_EWM_USER_ID) Long userId,
                                                  @RequestParam(defaultValue = "10") @Positive Integer limit) {
        return eventOrchestrator.getRecommendations(userId, limit);
    }

    @GetMapping("/{id}")
    public EventFullDto getEventById(
            @RequestHeader(value = X_EWM_USER_ID, required = false) Long userId,
            @PathVariable Long id
    ) {
        return userId == null ? eventOrchestrator.getById(id) : eventOrchestrator.getById(id, userId);
    }

    @PutMapping("/{eventId}/like")
    public void like(@RequestHeader(value = X_EWM_USER_ID) Long userId,
                     @PathVariable Long eventId) {
        eventOrchestrator.like(eventId, userId);
    }
}