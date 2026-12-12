package ru.practicum.events.client.request;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.practicum.common.dto.request.ParticipationRequestCount;
import ru.practicum.common.dto.request.RequestStatus;

import java.util.List;

@FeignClient(name = "request-service")
public interface ParticipationRequestClient {

    @GetMapping("/internal/requests/count")
    List<ParticipationRequestCount> getRequestCount(@RequestParam List<Long> eventIds,
                                                           @RequestParam RequestStatus status);

    @GetMapping("/internal/requests/exists")
    boolean existsConfirmed(@RequestParam Long userId,
                            @RequestParam Long eventId);

}
