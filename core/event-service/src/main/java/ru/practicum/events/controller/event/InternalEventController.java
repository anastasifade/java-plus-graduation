package ru.practicum.events.controller.event;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.common.dto.event.EventInternalDto;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.dto.event.SubscriptionEventSearchParams;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.service.event.EventOrchestrator;

import java.time.LocalDateTime;
import java.util.List;

@Loggable
@RestController
@RequestMapping(path = "/internal/events")
@RequiredArgsConstructor
public class InternalEventController {

    private final EventOrchestrator orchestrator;

    @GetMapping("/{eventId}")
    public EventInternalDto getEventDetails(@PathVariable Long eventId) {
        return orchestrator.getInternalDetailsById(eventId);
    }

    @GetMapping("/subscriptions")
    public List<EventShortDto> searchBySubscription(@RequestParam List<Long> authorIds,
                                                    @RequestParam(required = false) LocalDateTime start,
                                                    @RequestParam(required = false) LocalDateTime end,
                                                    @RequestParam(defaultValue = "0") Integer from,
                                                    @RequestParam(defaultValue = "10") Integer size) {
        SubscriptionEventSearchParams params = SubscriptionEventSearchParams.builder()
                .authorIds(authorIds)
                .start(start)
                .end(end)
                .from(from)
                .size(size)
                .build();

        return orchestrator.searchBySubscription(params);
    }
}
