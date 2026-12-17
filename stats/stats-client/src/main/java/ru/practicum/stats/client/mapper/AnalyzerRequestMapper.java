package ru.practicum.stats.client.mapper;

import ru.practicum.common.dto.analyzer.EventScore;
import ru.practicum.common.dto.analyzer.RecommendationsRequest;
import ru.practicum.common.dto.analyzer.SimilarEventRequest;
import ru.practicum.ewm.stats.proto.InteractionsCountRequestProto;
import ru.practicum.ewm.stats.proto.RecommendedEventProto;
import ru.practicum.ewm.stats.proto.SimilarEventsRequestProto;
import ru.practicum.ewm.stats.proto.UserPredictionsRequestProto;

import java.util.List;

public final class AnalyzerRequestMapper {

    private AnalyzerRequestMapper() {
    }

    public static InteractionsCountRequestProto toProto(List<Long> eventIds) {
        return InteractionsCountRequestProto.newBuilder()
                .addAllEventId(eventIds)
                .build();
    }

    public static SimilarEventsRequestProto toProto(SimilarEventRequest request) {
        return SimilarEventsRequestProto.newBuilder()
                .setUserId(request.userId())
                .setEventId(request.eventId())
                .setMaxResults(request.maxResults())
                .build();
    }

    public static UserPredictionsRequestProto toProto(RecommendationsRequest request) {
        return UserPredictionsRequestProto.newBuilder()
                .setUserId(request.userId())
                .setMaxResults(request.maxResults())
                .build();
    }

    public static EventScore toDomain(RecommendedEventProto proto) {
        return new EventScore(
                proto.getEventId(),
                proto.getScore()
        );
    }
}
