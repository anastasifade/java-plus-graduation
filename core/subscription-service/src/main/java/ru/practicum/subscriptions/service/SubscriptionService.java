package ru.practicum.subscriptions.service;

import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.subscriptions.dto.SubscriptionDto;

import java.util.List;

public interface SubscriptionService {

    void subscribe(UserShortDto subscriber, UserShortDto author);

    void unsubscribe(Long subscriberId, Long authorId);

    List<SubscriptionDto> getSubscriptions(Long userId);

    List<SubscriptionDto> getSubscribers(Long userId);

}
