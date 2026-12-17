package ru.practicum.stats.analyzer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.common.logging.Loggable;
import ru.practicum.ewm.stats.proto.InteractionsCountRequestProto;
import ru.practicum.ewm.stats.proto.RecommendedEventProto;
import ru.practicum.ewm.stats.proto.SimilarEventsRequestProto;
import ru.practicum.ewm.stats.proto.UserPredictionsRequestProto;
import ru.practicum.stats.analyzer.dto.CalculationRequest;
import ru.practicum.stats.analyzer.dto.EventPairScore;
import ru.practicum.stats.analyzer.dto.EventScore;
import ru.practicum.stats.analyzer.mapper.RecommendationMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Loggable
@RequiredArgsConstructor
public class RecommendationOrchestrator {

    private static final int DEFAULT_K = 10;

    private final UserActionService interactionService;
    private final EventSimilarityService similarityService;
    private final RecommendationCalculator calculator;

    public List<RecommendedEventProto> getInteractionsCount(InteractionsCountRequestProto request) {
        return interactionService.getScores(request.getEventIdList())
                .stream()
                .map(RecommendationMapper::toProto)
                .toList();
    }

    public List<RecommendedEventProto> getSimilar(SimilarEventsRequestProto request) {
        List<EventScore> comparedEvents = similarityService.getSimilarityScoresForEvent(request.getEventId());
        Set<Long> viewedEvents = interactionService.getViewedEventIds(request.getUserId());

        return comparedEvents.stream()
                .filter(compared -> !viewedEvents.contains(compared.event()))
                .sorted(Comparator.comparingDouble(EventScore::score).reversed())
                .limit(request.getMaxResults())
                .map(RecommendationMapper::toProto)
                .toList();
    }


    public List<RecommendedEventProto> getRecommendations(UserPredictionsRequestProto request) {
        List<Long> recentlyViewed = interactionService.getRecentlyViewed(
                request.getUserId(),
                request.getMaxResults()
        );

        if (recentlyViewed.isEmpty()) {
            log.info("User has not interacted with any events. No recommendations returned.");
            return List.of();
        }

        List<EventPairScore> mostSimilar = findSimilar(recentlyViewed, request.getMaxResults());
        Set<Long> mostSimilarEvents = toMostSimilarEvents(mostSimilar);

        CalculationRequest calculationRequest = prepareCalculationRequest(mostSimilarEvents, request.getUserId());
        return calculator.calculate(calculationRequest)
                .stream()
                .map(RecommendationMapper::toProto)
                .sorted(Comparator.comparingDouble(RecommendedEventProto::getScore).reversed())
                .toList();
    }

    private List<EventPairScore> findSimilar(List<Long> viewed, int limit) {
        Set<Long> viewedEvents = viewed.stream().collect(Collectors.toSet());
        return similarityService.findMostSimilar(viewedEvents, limit);
    }

    private Set<Long> toMostSimilarEvents(List<EventPairScore> eventPairs) {
        return eventPairs.stream()
                .map(EventPairScore::comparedEvent)
                .collect(Collectors.toSet());
    }

    private CalculationRequest prepareCalculationRequest(Set<Long> candidates, Long user) {
        List<EventScore> viewedEvents = interactionService.getViewedEventsWithScores(user);
        Set<Long> viewedEventIds = interactionService.getViewedEventIds(user);

        Map<Long, List<EventPairScore>> similarViewedByCandidateEvent = getNeighbours(candidates, viewedEventIds);

        return new CalculationRequest(
                toPrimitiveMap(viewedEvents),
                toPrimitiveMap(similarViewedByCandidateEvent),
                candidates,
                viewedEventIds
        );
    }

    private Map<Long, List<EventPairScore>> getNeighbours(Set<Long> candidates, Set<Long> viewed) {
        return similarityService
                .findSimilarViewed(candidates, viewed)
                .stream()
                .collect(Collectors.groupingBy(EventPairScore::comparedEvent,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparingDouble(EventPairScore::score).reversed())
                                        .limit(DEFAULT_K)
                                        .toList()
                        )));
    }

    private Map<Long, Double> toPrimitiveMap(List<EventScore> ratings) {
        return ratings.stream()
                .collect(Collectors.toMap(
                        EventScore::event,
                        EventScore::score,
                        Math::max
                ));
    }

    private Map<Long, Map<Long, Double>> toPrimitiveMap(Map<Long, List<EventPairScore>> pairs) {
        return pairs.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .collect(Collectors.toMap(
                                        EventPairScore::viewedEvent,
                                        EventPairScore::score,
                                        Math::max
                                ))
                ));
    }

}
