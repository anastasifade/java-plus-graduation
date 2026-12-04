package ru.practicum.requests.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.common.logging.Loggable;
import ru.practicum.requests.dto.ParticipationRequestDto;
import ru.practicum.requests.dto.ParticipationStatusUpdateRequest;
import ru.practicum.requests.dto.ParticipationStatusUpdateResult;
import ru.practicum.requests.service.ParticipationRequestOrchestrator;

import java.util.List;

@Loggable
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/users/{userId}")
public class ParticipationRequestController {

    private final ParticipationRequestOrchestrator requestOrchestrator;

    @GetMapping("/requests")
    public List<ParticipationRequestDto> getUserRequests(@PathVariable Long userId) {
        return requestOrchestrator.getByRequester(userId);
    }

    @PostMapping("/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public ParticipationRequestDto createRequest(@PathVariable Long userId,
                                                 @RequestParam Long eventId) {
        return requestOrchestrator.create(userId, eventId);
    }

    @PatchMapping("/requests/{requestId}/cancel")
    public ParticipationRequestDto cancelRequest(@PathVariable Long userId,
                                                 @PathVariable Long requestId) {
        return requestOrchestrator.cancel(userId, requestId);
    }

    @GetMapping("/events/{eventId}/requests")
    public List<ParticipationRequestDto> getEventRequests(@PathVariable Long userId,
                                                          @PathVariable Long eventId) {
        return requestOrchestrator.getByEvent(userId, eventId);
    }

    @PatchMapping("/events/{eventId}/requests")
    public ParticipationStatusUpdateResult changeRequestStatus(@PathVariable Long userId,
                                                               @PathVariable Long eventId,
                                                               @Valid @RequestBody
                                                               ParticipationStatusUpdateRequest statusUpdateResult) {
        return requestOrchestrator.updateStatus(userId, eventId, statusUpdateResult);
    }

}
