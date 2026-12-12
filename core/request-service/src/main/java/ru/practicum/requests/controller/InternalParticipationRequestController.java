package ru.practicum.requests.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.practicum.common.dto.request.ParticipationRequestCount;
import ru.practicum.common.dto.request.RequestStatus;
import ru.practicum.common.logging.Loggable;
import ru.practicum.requests.service.ParticipationRequestOrchestrator;

import java.util.List;

@Loggable
@RestController
@RequestMapping("/internal/requests")
@RequiredArgsConstructor
public class InternalParticipationRequestController {

    private final ParticipationRequestOrchestrator orchestrator;

    @GetMapping("/count")
    public List<ParticipationRequestCount> getRequestCount(@RequestParam List<Long> eventIds,
                                                           @RequestParam(defaultValue = "CONFIRMED") RequestStatus status) {
        return orchestrator.countAllByEventAndStatus(eventIds, status);
    }

    @GetMapping("/exists")
    public boolean existsConfirmed(@RequestParam Long userId,
                                   @RequestParam Long eventId) {
        return orchestrator.existsConfirmed(userId, eventId);
    }

}
