package ru.practicum.subscriptions.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.practicum.common.dto.event.EventShortDto;

import java.time.LocalDateTime;
import java.util.List;

@FeignClient(name = "event-service", fallbackFactory = EventClientFallbackFactory.class)
public interface EventClient {

    @GetMapping("/internal/events/subscriptions")
    List<EventShortDto> searchBySubscription(@RequestParam List<Long> authorIds,
                                             @RequestParam LocalDateTime start,
                                             @RequestParam LocalDateTime end,
                                             @RequestParam Integer from,
                                             @RequestParam Integer size);

}
