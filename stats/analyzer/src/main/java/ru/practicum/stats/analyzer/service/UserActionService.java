package ru.practicum.stats.analyzer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.common.logging.Loggable;
import ru.practicum.ewm.stats.avro.UserActionAvro;
import ru.practicum.stats.analyzer.dto.EventScore;
import ru.practicum.stats.analyzer.mapper.UserActionMapper;
import ru.practicum.stats.analyzer.model.UserAction;
import ru.practicum.stats.analyzer.repository.UserActionRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Loggable
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserActionService {

    private final UserActionRepository repository;

    public List<EventScore> getScores(List<Long> eventIds) {
        Map<Long, Double> scoreSumsByEvents = repository.findAllByEventIn(eventIds)
                .stream()
                .collect(Collectors.groupingBy(UserAction::getEvent,
                        Collectors.summingDouble(UserAction::getScore)));

        return scoreSumsByEvents.entrySet()
                .stream()
                .map(entry -> new EventScore(entry.getKey(), entry.getValue()))
                .toList();
    }

    public Set<Long> getViewedEventIds(Long user) {
        return repository.findAllViewed(user)
                .stream()
                .collect(Collectors.toSet());
    }

    public List<EventScore> getViewedEventsWithScores(Long user) {
        return repository.findAllByUser(user)
                .stream()
                .map(interaction -> new EventScore(
                        interaction.getEvent(),
                        interaction.getScore()
                ))
                .toList();
    }

    public List<Long> getRecentlyViewed(Long user, int limit) {
        return repository.findRecentlyViewed(user, Limit.of(limit));
    }

    @Transactional
    public void register(UserActionAvro request) {
        Optional<UserAction> previousActionOptional =
                findExistingByUserAndEvent(request.getUserId(), request.getEventId());

        if (previousActionOptional.isPresent()) {
            UserAction previousAction = previousActionOptional.get();

            if (previousAction.isAfter(request.getTimestamp())) {
                log.info("A more recent user action exists: {}. No changes made.", previousAction);
                return;
            }
            update(previousAction, request);
        } else {
            create(request);
        }
    }

    private Optional<UserAction> findExistingByUserAndEvent(Long userId, Long eventId) {
        return repository.findByUserAndEvent(userId, eventId);
    }

    private void create(UserActionAvro request) {
        UserAction action = UserActionMapper.toUserAction(request);
        action = repository.save(action);

        log.info("New user action recorded: {}.", action);
    }

    private void update(UserAction existing, UserActionAvro request) {
        UserActionMapper.updateUserAction(existing, request);
        repository.save(existing);

        log.info("User action updated to: {}.", existing);
    }
}
