package ru.practicum.subscriptions.controller;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.dto.event.SubscriptionEventSearchParams;
import ru.practicum.common.exception.ForbiddenException;
import ru.practicum.common.logging.Loggable;
import ru.practicum.subscriptions.dto.SubscriptionDto;
import ru.practicum.subscriptions.service.SubscriptionOrchestrator;

import java.time.LocalDateTime;
import java.util.List;

import static ru.practicum.common.core.constants.Format.DATE_TIME_PATTERN;
import static ru.practicum.common.core.constants.HeaderConstants.X_EWM_USER_ID;

@Loggable
@Validated
@RestController
@RequestMapping(path = "/users/{userId}")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionOrchestrator subscriptionOrchestrator;

    @PostMapping("/subscriptions/{authorId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void subscribe(@PathVariable(name = "userId") Long userId,
                          @PathVariable(name = "authorId") Long authorId,
                          @RequestHeader(X_EWM_USER_ID) Long requesterId) {
        authorize(requesterId, userId);
        subscriptionOrchestrator.subscribe(userId, authorId);
    }

    @DeleteMapping("/subscriptions/{authorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsubscribe(@PathVariable(name = "userId") Long userId,
                            @PathVariable(name = "authorId") Long authorId,
                            @RequestHeader(X_EWM_USER_ID) Long requesterId) {
        authorize(requesterId, userId);
        subscriptionOrchestrator.unsubscribe(userId, authorId);
    }

    @GetMapping("/subscriptions")
    public List<SubscriptionDto> getSubscriptions(@PathVariable(name = "userId") Long userId,
                                                  @RequestHeader(X_EWM_USER_ID) Long requesterId) {
        authorize(requesterId, userId);
        return subscriptionOrchestrator.getSubscriptions(userId);
    }

    @GetMapping("/subscribers")
    public List<SubscriptionDto> getSubscribers(@PathVariable(name = "userId") Long userId,
                                                @RequestHeader(X_EWM_USER_ID) Long requesterId) {
        authorize(requesterId, userId);
        return subscriptionOrchestrator.getSubscribers(userId);
    }

    @GetMapping("/subscriptions/events")
    public List<EventShortDto> getEventsFromSubscriptions(@PathVariable(name = "userId") Long userId,

                                                          @RequestHeader(X_EWM_USER_ID) Long requesterId,

                                                          @RequestParam(required = false)
                                                          @DateTimeFormat(pattern = DATE_TIME_PATTERN)
                                                          LocalDateTime start,

                                                          @RequestParam(required = false)
                                                          @DateTimeFormat(pattern = DATE_TIME_PATTERN)
                                                          LocalDateTime end,

                                                          @RequestParam(defaultValue = "0")
                                                          @PositiveOrZero Integer from,

                                                          @RequestParam(defaultValue = "10")
                                                          @Positive Integer size
    ) {

        authorize(requesterId, userId);
        SubscriptionEventSearchParams params = SubscriptionEventSearchParams.builder()
                .start(start)
                .end(end)
                .from(from)
                .size(size)
                .build();
        return subscriptionOrchestrator.getEventsBySubscriptions(userId, params);
    }

    private void authorize(Long requesterId, Long targetId) {
        if (!targetId.equals(requesterId)) {
            throw new ForbiddenException(String.format("User [id=%d] unauthorized to access subscriptions of user[id=%d]",
                    requesterId, targetId));
        }
    }

}
