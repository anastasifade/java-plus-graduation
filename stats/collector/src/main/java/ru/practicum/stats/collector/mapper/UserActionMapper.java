package ru.practicum.stats.collector.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.ewm.stats.avro.ActionTypeAvro;
import ru.practicum.ewm.stats.avro.UserActionAvro;
import ru.practicum.ewm.stats.proto.ActionTypeProto;
import ru.practicum.ewm.stats.proto.UserActionProto;

import java.time.Instant;
import java.util.Map;

@UtilityClass
public class UserActionMapper {

    private final Map<ActionTypeProto, ActionTypeAvro> actionTypes = Map.of(
            ActionTypeProto.ACTION_VIEW, ActionTypeAvro.ACTION_VIEW,
            ActionTypeProto.ACTION_REGISTER, ActionTypeAvro.ACTION_REGISTER,
            ActionTypeProto.ACTION_LIKE, ActionTypeAvro.ACTION_LIKE
    );

    public UserActionAvro toAvro(UserActionProto action) {
        return UserActionAvro.newBuilder()
                .setUserId(action.getUserId())
                .setEventId(action.getEventId())
                .setActionType(actionTypes.get(action.getActionType()))
                .setTimestamp(Instant.ofEpochSecond(action.getTimestamp().getSeconds(),
                        action.getTimestamp().getNanos()))
                .build();
    }
}
