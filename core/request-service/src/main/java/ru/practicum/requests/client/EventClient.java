package ru.practicum.requests.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.practicum.common.dto.event.EventInternalDto;

@FeignClient(name = "event-service", fallbackFactory = EventClientFallbackFactory.class)
public interface EventClient {

    @GetMapping("/internal/events/{eventId}")
    EventInternalDto getEventDetails(@PathVariable Long eventId);

}
