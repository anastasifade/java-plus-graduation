package ru.practicum.stats.analyzer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.common.logging.Loggable;
import ru.practicum.ewm.stats.avro.EventSimilarityAvro;
import ru.practicum.stats.analyzer.dto.EventPairScore;
import ru.practicum.stats.analyzer.dto.EventScore;
import ru.practicum.stats.analyzer.mapper.EventSimilarityMapper;
import ru.practicum.stats.analyzer.model.EventSimilarity;
import ru.practicum.stats.analyzer.repository.EventSimilarityRepository;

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
public class EventSimilarityService {

    /**
     * Limit multiplier increases the max results limit artificially to account for potential duplicate results
     * that will be filtered out afterward.
     */
    private static final int LIMIT_MULTIPLIER = 3;

    private final EventSimilarityRepository repository;

    public List<EventScore> getSimilarityScoresForEvent(Long event) {
        return asEventScore(repository.findAllByEvent(event), event);
    }

    public List<EventPairScore> findMostSimilar(Set<Long> events, int limit) {
        return asEventScore(repository.findMostSimilarTo(events, Limit.of(limit * LIMIT_MULTIPLIER)), events)
                .stream()
                .limit(limit)
                .toList();
    }

    public List<EventPairScore> findSimilarViewed(Set<Long> comparedEvents, Set<Long> viewedEvents) {
        return asEventScore(repository.findMostSimilarViewed(comparedEvents, viewedEvents), viewedEvents);
    }

    @Transactional
    public void register(EventSimilarityAvro request) {
        Optional<EventSimilarity> existingSimilarityOptional = findExistingByEventPair(
                Math.min(request.getEventA(), request.getEventB()),
                Math.max(request.getEventA(), request.getEventB())
        );

        if (existingSimilarityOptional.isPresent()) {
            EventSimilarity existingSimilarity = existingSimilarityOptional.get();
            if (existingSimilarity.isAfter(request.getTimestamp())) {
                log.info("A more recent event similarity record exists: {}. No changes made.", existingSimilarity);
                return;
            }

            update(existingSimilarity, request);
        } else {
            create(request);
        }
    }

    private Optional<EventSimilarity> findExistingByEventPair(Long first, Long second) {
        return repository.findByFirstEventAndSecondEvent(first, second);
    }

    private void create(EventSimilarityAvro request) {
        EventSimilarity similarity = EventSimilarityMapper.toSimilarity(request);
        similarity = repository.save(similarity);

        log.info("New event similarity record created: {}.", similarity);
    }

    private void update(EventSimilarity existing, EventSimilarityAvro request) {
        EventSimilarityMapper.updateSimilarity(existing, request);
        repository.save(existing);

        log.info("Event similarity score updated: {}.", existing);
    }

    private List<EventPairScore> asEventScore(List<EventSimilarity> similarEvents,
                                              Set<Long> viewedEvents) {
        Map<Long, Double> maxScoresByComparedEvent = similarEvents.stream()
                .collect(Collectors.toMap(
                        similarity -> getComparedEvent(similarity, viewedEvents),
                        EventSimilarity::getScore,
                        Math::max
                ));

        return similarEvents.stream()
                .map(similarity -> new EventPairScore(
                        getViewedEvent(similarity, viewedEvents),
                        getComparedEvent(similarity, viewedEvents),
                        0.0))
                .distinct()
                .map(pair -> pair.toBuilder()
                        .score(maxScoresByComparedEvent.getOrDefault(pair.comparedEvent(), 0.0))
                        .build())
                .toList();
    }

    private List<EventScore> asEventScore(List<EventSimilarity> similarEvents,
                                          Long viewedEvent) {
        Map<Long, Double> scoresByComparedEvent = similarEvents.stream()
                .collect(Collectors.toMap(
                        similarity -> getComparedEvent(similarity, viewedEvent),
                        EventSimilarity::getScore
                ));

        return scoresByComparedEvent.entrySet()
                .stream()
                .map(entry -> new EventScore(
                        entry.getKey(),
                        entry.getValue()
                ))
                .toList();
    }

    private Long getViewedEvent(EventSimilarity similarity, Set<Long> viewedEvents) {
        return viewedEvents.contains(similarity.getFirstEvent()) ?
                similarity.getFirstEvent() : similarity.getSecondEvent();
    }

    private Long getComparedEvent(EventSimilarity similarity, Long viewedEvent) {
        return viewedEvent.equals(similarity.getFirstEvent()) ?
                similarity.getSecondEvent() : similarity.getFirstEvent();
    }

    private Long getComparedEvent(EventSimilarity similarity, Set<Long> viewedEvents) {
        return viewedEvents.contains(similarity.getFirstEvent()) ?
                similarity.getSecondEvent() : similarity.getFirstEvent();
    }
}
