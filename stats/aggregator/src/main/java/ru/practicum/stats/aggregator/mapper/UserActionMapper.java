package ru.practicum.stats.aggregator.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.ewm.stats.avro.ActionTypeAvro;
import ru.practicum.ewm.stats.avro.UserActionAvro;
import ru.practicum.stats.aggregator.domain.EventId;
import ru.practicum.stats.aggregator.domain.WeightUpdateRequest;
import ru.practicum.stats.aggregator.domain.UserId;

import java.util.Map;

@UtilityClass
public class UserActionMapper {

    private final Map<ActionTypeAvro, Double> weightByAction = Map.of(
            ActionTypeAvro.ACTION_VIEW, 0.4,
            ActionTypeAvro.ACTION_REGISTER, 0.8,
            ActionTypeAvro.ACTION_LIKE, 1.0
    );

    public WeightUpdateRequest toDomainModel(UserActionAvro avro) {
        return new WeightUpdateRequest(
                new EventId(avro.getEventId()),
                new UserId(avro.getUserId()),
                weightByAction.get(avro.getActionType())
        );
    }
}
