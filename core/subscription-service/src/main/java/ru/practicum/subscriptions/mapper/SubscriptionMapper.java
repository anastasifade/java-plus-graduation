package ru.practicum.subscriptions.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.subscriptions.dto.SubscriptionDto;
import ru.practicum.subscriptions.model.Subscription;

import java.time.LocalDateTime;

@UtilityClass
public class SubscriptionMapper {

    public SubscriptionDto toSubscriptionDto(Subscription subscription) {
        UserShortDto subscriber = new UserShortDto(subscription.getSubscriberId(), subscription.getSubscriberName());
        UserShortDto author = new UserShortDto(subscription.getAuthorId(), subscription.getAuthorName());
        return new SubscriptionDto(subscription.getId(),
                subscriber,
                author,
                subscription.getCreatedAt()
        );
    }

    public Subscription toSubscription(UserShortDto subscriber, UserShortDto author) {
        Subscription subscription = new Subscription();

        subscription.setSubscriberId(subscriber.id());
        subscription.setSubscriberName(subscriber.name());

        subscription.setAuthorId(author.id());
        subscription.setAuthorName(author.name());

        subscription.setCreatedAt(LocalDateTime.now());

        return subscription;
    }

}