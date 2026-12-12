package ru.practicum.stats.analyzer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.common.logging.Loggable;
import ru.practicum.ewm.stats.proto.InteractionsCountRequestProto;
import ru.practicum.ewm.stats.proto.RecommendedEventProto;
import ru.practicum.ewm.stats.proto.SimilarEventsRequestProto;
import ru.practicum.ewm.stats.proto.UserPredictionsRequestProto;
import ru.practicum.stats.analyzer.dto.EventPairScore;
import ru.practicum.stats.analyzer.dto.EventScore;
import ru.practicum.stats.analyzer.mapper.RecommendationMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Loggable
@RequiredArgsConstructor
public class RecommendationOrchestrator {

    private final UserActionService interactionService;
    private final EventSimilarityService similarityService;

    public List<RecommendedEventProto> getInteractionsCount(InteractionsCountRequestProto request) {
        return interactionService.getScores(request.getEventIdList())
                .stream()
                .map(RecommendationMapper::toInteractionsCountProto)
                .toList();
    }

    public List<RecommendedEventProto> getSimilar(SimilarEventsRequestProto request) {
        List<EventScore> comparedEvents = similarityService.getSimilarityScoresForEvent(request.getEventId());
        Set<Long> viewedEvents = interactionService.getViewedEventIds(request.getUserId());

        return comparedEvents.stream()
                .filter(compared -> !viewedEvents.contains(compared.event()))
                .sorted(Comparator.comparingDouble(EventScore::score).reversed())
                .limit(request.getMaxResults())
                .map(RecommendationMapper::toSimilarEventProto)
                .toList();
    }


    public List<RecommendedEventProto> getRecommendations(UserPredictionsRequestProto request) {
        List<EventScore> recentlyViewed = interactionService.getRecentlyViewed(
                request.getUserId(),
                request.getMaxResults()
        );

        if (recentlyViewed.isEmpty()) {
            log.info("User has not interacted with any events. No recommendations returned.");
            return List.of();
        }

        List<EventPairScore> mostSimilar = findSimilar(recentlyViewed, request.getMaxResults());


    }

    private List<EventPairScore> findSimilar(List<EventScore> viewed, int limit) {
        Set<Long> viewedEvents = viewed.stream()
                .map(EventScore::event)
                .collect(Collectors.toSet());

        return similarityService.findMostSimilar(viewedEvents, limit);
    }

}
