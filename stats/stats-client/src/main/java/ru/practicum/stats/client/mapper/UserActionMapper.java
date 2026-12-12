package ru.practicum.stats.client.mapper;

import com.google.protobuf.Timestamp;
import ru.practicum.common.dto.action.ActionType;
import ru.practicum.common.dto.action.UserAction;
import ru.practicum.ewm.stats.proto.ActionTypeProto;
import ru.practicum.ewm.stats.proto.UserActionProto;

import java.util.Map;

public final class UserActionMapper {

    private static final Map<ActionType, ActionTypeProto> types = Map.of(
            ActionType.ACTION_VIEW, ActionTypeProto.ACTION_VIEW,
            ActionType.ACTION_REGISTER, ActionTypeProto.ACTION_REGISTER,
            ActionType.ACTION_LIKE, ActionTypeProto.ACTION_LIKE
    );

    private UserActionMapper() {
    }

    public static UserActionProto toProto(UserAction action) {
        return UserActionProto.newBuilder()
                .setUserId(action.userId())
                .setEventId(action.eventId())
                .setActionType(types.get(action.type()))
                .setTimestamp(Timestamp.newBuilder()
                        .setSeconds(action.timestamp().getEpochSecond())
                        .setNanos(action.timestamp().getNano())
                        .build())
                .build();
    }

}
