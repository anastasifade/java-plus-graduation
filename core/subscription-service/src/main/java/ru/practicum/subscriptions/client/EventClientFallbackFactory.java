package ru.practicum.subscriptions.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import ru.practicum.common.exception.BusinessException;
import ru.practicum.common.exception.ServiceUnavailableException;

@Slf4j
@Component
public class EventClientFallbackFactory implements FallbackFactory<EventClient> {
    @Override
    public EventClient create(Throwable cause) {
        if (cause instanceof BusinessException be) {
            throw be;
        }

        return (ids, start, end, from, size) -> {
            log.warn("Event service unavailable.");
            throw new ServiceUnavailableException("Couldn't fetch event details. Try again later.");
        };
    }
}
