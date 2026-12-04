package ru.practicum.events.controller.event;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.common.dto.event.EventState;
import ru.practicum.common.exception.BadRequestException;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.dto.event.EventAdminSearchParams;
import ru.practicum.events.dto.event.EventFullDto;
import ru.practicum.events.dto.event.UpdateEventAdminRequest;
import ru.practicum.events.service.event.EventOrchestrator;

import java.time.LocalDateTime;
import java.util.List;

import static ru.practicum.common.core.constants.Format.DATE_TIME_PATTERN;

@Loggable
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/events")
public class AdminEventController {
    private final EventOrchestrator eventOrchestrator;

    @GetMapping
    public List<EventFullDto> getEvents(@RequestParam(required = false) List<Long> users,
                                        @RequestParam(required = false) List<EventState> states,
                                        @RequestParam(required = false) List<Long> categories,

                                        @RequestParam(required = false)
                                        @DateTimeFormat(pattern = DATE_TIME_PATTERN)
                                        LocalDateTime rangeStart,

                                        @RequestParam(required = false)
                                        @DateTimeFormat(pattern = DATE_TIME_PATTERN)
                                        LocalDateTime rangeEnd,

                                        @RequestParam(defaultValue = "0") @PositiveOrZero Integer from,
                                        @RequestParam(defaultValue = "10") @Positive Integer size) {

        if (rangeStart != null && rangeEnd != null && rangeStart.isAfter(rangeEnd)) {
            throw new BadRequestException("rangeStart must be before rangeEnd");
        }

        EventAdminSearchParams params = new EventAdminSearchParams(users, states, categories, rangeStart, rangeEnd,
                from, size);
        return eventOrchestrator.searchAdmin(params);
    }

    @PatchMapping("/{eventId}")
    public EventFullDto updateEvent(@PathVariable Long eventId,
                                    @Valid @RequestBody UpdateEventAdminRequest updateEventAdminRequest) {
        return eventOrchestrator.updateByAdmin(eventId, updateEventAdminRequest);
    }

}
