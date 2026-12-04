package ru.practicum.subscriptions.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.client.common.user.UserClient;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.dto.event.SubscriptionEventSearchParams;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.common.logging.Loggable;
import ru.practicum.subscriptions.client.EventClient;
import ru.practicum.subscriptions.dto.SubscriptionDto;

import java.util.List;

@Loggable
@Service
@RequiredArgsConstructor
public class SubscriptionOrchestrator {

    private final EventClient eventClient;
    private final UserClient userClient;
    private final SubscriptionService service;

    public void subscribe(Long subscriberId, Long authorId) {
        UserShortDto subscriber = getUser(subscriberId);
        UserShortDto author = getUser(authorId);
        service.subscribe(subscriber, author);
    }

    public void unsubscribe(Long subscriberId, Long authorId) {
        validateUser(subscriberId);
        validateUser(authorId);
        service.unsubscribe(subscriberId, authorId);
    }

    public List<SubscriptionDto> getSubscriptions(Long subscriberId) {
        validateUser(subscriberId);
        return service.getSubscriptions(subscriberId);
    }

    public List<SubscriptionDto> getSubscribers(Long authorId) {
        validateUser(authorId);
        return service.getSubscribers(authorId);
    }

    public List<EventShortDto> getEventsBySubscriptions(Long subscriberId, SubscriptionEventSearchParams params) {
        List<Long> ids = getSubscriptions(subscriberId)
                .stream()
                .map(subscription -> subscription.author().id())
                .toList();

        return eventClient.searchBySubscription(ids, params.start(), params.end(), params.from(), params.size());
    }

    /**
     * Calls {@link  #getUser(Long id)}  to validate user id. If no such user exists, NotFoundException is thrown.
     * Results of getUser(Long id) method are ignored.
     *
     * @param userId user id
     */
    private void validateUser(Long userId) {
        getUser(userId);
    }

    private UserShortDto getUser(Long userId) {
        return userClient.getById(userId);
    }

}
