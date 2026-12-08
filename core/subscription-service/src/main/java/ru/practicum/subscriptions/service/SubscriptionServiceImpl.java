package ru.practicum.subscriptions.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.common.exception.ConflictException;
import ru.practicum.subscriptions.dto.SubscriptionDto;
import ru.practicum.subscriptions.mapper.SubscriptionMapper;
import ru.practicum.subscriptions.model.Subscription;
import ru.practicum.subscriptions.repository.SubscriptionRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository repository;

    @Override
    @Transactional
    public void subscribe(UserShortDto subscriber, UserShortDto author) {
        if (subscriber.id().equals(author.id())) {
            log.warn("No subscription created: user [id={}] request to subscribe to self.", subscriber.id());
            throw new ConflictException("Cannot subscribe to self.");
        }

        if (existsSubscription(subscriber.id(), author.id())) {
            log.warn("No subscription created: user [id={}] already subscribed to user [id={}].",
                    subscriber.id(), author.id());
            throw new ConflictException("Cannot create a subscription: already subscribed.");
        }

        Subscription subscription = SubscriptionMapper.toSubscription(subscriber, author);
        repository.save(subscription);
        log.info("Subscription created: {}.", subscription);
    }

    @Override
    @Transactional
    public void unsubscribe(Long subscriberId, Long authorId) {
        if (!existsSubscription(subscriberId, authorId)) {
            log.warn("No subscription removed: user [id={}] was not subscribed to user [id={}].",
                    subscriberId, authorId);
            return;
        }

        repository.deleteBySubscriberIdAndAuthorId(subscriberId, authorId);
        log.info("Subscription [subscriber id = {}, author id = {}] successfully removed.", subscriberId, authorId);
    }

    @Override
    public List<SubscriptionDto> getSubscriptions(Long subscriberId) {
        return asDto(repository.findBySubscriberId(subscriberId));
    }

    @Override
    public List<SubscriptionDto> getSubscribers(Long authorId) {
        return asDto(repository.findByAuthorId(authorId));
    }

    private boolean existsSubscription(Long subscriberId, Long authorId) {
        return repository.existsBySubscriberIdAndAuthorId(subscriberId, authorId);
    }

    private List<SubscriptionDto> asDto(List<Subscription> subscriptions) {
        return subscriptions.stream()
                .map(SubscriptionMapper::toSubscriptionDto)
                .toList();
    }
}

