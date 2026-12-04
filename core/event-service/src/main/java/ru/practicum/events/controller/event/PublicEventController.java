package ru.practicum.events.controller.event;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.exception.BadRequestException;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.client.stats.StatsClientGateway;
import ru.practicum.events.dto.event.EventFullDto;
import ru.practicum.events.dto.event.EventSearchParams;
import ru.practicum.events.enums.EventSort;
import ru.practicum.events.service.event.EventOrchestrator;

import java.time.LocalDateTime;
import java.util.List;

import static ru.practicum.common.core.constants.Format.DATE_TIME_PATTERN;

@Loggable
@Validated
@RestController
@RequestMapping(path = "/events")
@RequiredArgsConstructor
public class PublicEventController {

    private final EventOrchestrator eventOrchestrator;
    private final StatsClientGateway statsClient;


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
            @RequestParam(defaultValue = "10") @Positive Integer size,
            HttpServletRequest request) {
        if (rangeStart != null && rangeEnd != null && rangeStart.isAfter(rangeEnd)) {
            throw new BadRequestException("rangeStart must be before rangeEnd");
        }
        saveHit(request);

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

    @GetMapping("/{id}")
    public EventFullDto getEventById(
            @PathVariable Long id,
            HttpServletRequest request) {
        saveHit(request);
        return eventOrchestrator.getById(id);
    }

    private void saveHit(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String ip = request.getRemoteAddr();

        statsClient.saveHit(
                "main-service",
                uri,
                ip
        );
    }
}