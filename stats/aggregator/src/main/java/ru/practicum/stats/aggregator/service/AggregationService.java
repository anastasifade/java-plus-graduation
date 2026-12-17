package ru.practicum.stats.aggregator.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.common.logging.Loggable;
import ru.practicum.ewm.stats.avro.EventSimilarityAvro;
import ru.practicum.ewm.stats.avro.UserActionAvro;
import ru.practicum.stats.aggregator.domain.EventSimilarityCalculationRequest;
import ru.practicum.stats.aggregator.domain.WeightUpdateRequest;
import ru.practicum.stats.aggregator.domain.WeightUpdateStatus;
import ru.practicum.stats.aggregator.mapper.EventSimilarityMapper;
import ru.practicum.stats.aggregator.mapper.UserActionMapper;
import ru.practicum.stats.aggregator.storage.UserActionWeightsStorage;

import java.util.List;

@Service
@Loggable
@RequiredArgsConstructor
public class AggregationService {

    private final UserActionWeightsStorage userActionWeights;
    private final EventSimilarityCalculator similarityCalculator;

    public List<EventSimilarityAvro> handle(UserActionAvro action) {
        WeightUpdateRequest request = UserActionMapper.toDomainModel(action);
        WeightUpdateStatus status = userActionWeights.update(request);

        if (!status.wasUpdated()) {
            return List.of();
        }

        EventSimilarityCalculationRequest calculationRequest = getCalculationRequest(request, status);
        return similarityCalculator.calculate(calculationRequest)
                .stream()
                .map(sim -> EventSimilarityMapper.toAvro(sim, action.getTimestamp()))
                .toList();
    }

    private EventSimilarityCalculationRequest getCalculationRequest(WeightUpdateRequest request,
                                                                    WeightUpdateStatus updateStatus) {
        return new EventSimilarityCalculationRequest(
                request.event(),
                userActionWeights.getWeightsForComparedEvents(request),
                updateStatus
        );
    }

}
