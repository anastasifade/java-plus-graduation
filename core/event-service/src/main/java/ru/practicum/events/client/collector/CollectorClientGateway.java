package ru.practicum.events.client.collector;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.practicum.common.dto.action.ActionType;
import ru.practicum.common.dto.action.UserAction;
import ru.practicum.stats.client.collector.CollectorClient;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class CollectorClientGateway {

    private final CollectorClient client;

    public void saveView(Long userId, Long eventId) {
        saveAction(userId, eventId, ActionType.ACTION_VIEW);
    }

    public void saveLike(Long userId, Long eventId) {
        saveAction(userId, eventId, ActionType.ACTION_LIKE);
    }

    private void saveAction(Long userId, Long eventId, ActionType type) {
        try {
            client.registerAction(new UserAction(
                    userId,
                    eventId,
                    type,
                    Instant.now()
            ));
        } catch (Exception e) {
            log.error("Failed to save user action information to stats: {}.", e.getMessage(), e);
        }
    }
}
