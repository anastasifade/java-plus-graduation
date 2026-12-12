package ru.practicum.stats.client.analyzer;

import net.devh.boot.grpc.client.inject.GrpcClient;
import ru.practicum.common.dto.analyzer.EventScore;
import ru.practicum.common.dto.analyzer.RecommendationsRequest;
import ru.practicum.common.dto.analyzer.SimilarEventRequest;
import ru.practicum.common.logging.Loggable;
import ru.practicum.ewm.stats.proto.*;
import ru.practicum.stats.client.mapper.AnalyzerRequestMapper;

import java.util.*;
import java.util.stream.StreamSupport;

@Loggable
public class AnalyzerClient {

    @GrpcClient("analyzer")
    private RecommendationsControllerGrpc.RecommendationsControllerBlockingStub client;

    public List<EventScore> getInteractionsCount(List<Long> eventIds) {
        Iterator<RecommendedEventProto> iterator =
                client.getInteractionsCount(AnalyzerRequestMapper.toProto(eventIds));

        return asList(iterator);
    }

    public List<EventScore> getSimilarEvents(SimilarEventRequest request) {
        Iterator<RecommendedEventProto> iterator =
                client.getSimilarEvents(AnalyzerRequestMapper.toProto(request));

        return asList(iterator);
    }

    public List<EventScore> getRecommendations(RecommendationsRequest request) {
        Iterator<RecommendedEventProto> iterator =
                client.getRecommendationsForUser(AnalyzerRequestMapper.toProto(request));

        return asList(iterator);
    }

    private List<EventScore> asList(Iterator<RecommendedEventProto> iterator) {
        return StreamSupport.stream(Spliterators.spliteratorUnknownSize(iterator, Spliterator.ORDERED), false)
                .map(AnalyzerRequestMapper::toDomain)
                .toList();
    }
}
