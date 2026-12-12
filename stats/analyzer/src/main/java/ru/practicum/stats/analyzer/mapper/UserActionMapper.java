package ru.practicum.stats.analyzer.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.ewm.stats.avro.ActionTypeAvro;
import ru.practicum.ewm.stats.avro.UserActionAvro;
import ru.practicum.stats.analyzer.model.UserAction;

import java.util.Map;

@UtilityClass
public class UserActionMapper {
    private final Map<ActionTypeAvro, Double> scoreByAction = Map.of(
            ActionTypeAvro.ACTION_VIEW, 0.4,
            ActionTypeAvro.ACTION_REGISTER, 0.8,
            ActionTypeAvro.ACTION_LIKE, 1.0
    );

    public UserAction toUserAction(UserActionAvro avro) {
        UserAction action = new UserAction();
        action.setUser(avro.getUserId());
        action.setEvent(avro.getEventId());
        action.setScore(scoreByAction.get(avro.getActionType()));
        action.setTimestamp(avro.getTimestamp());
        return action;
    }

    public void updateUserAction(UserAction existing, UserActionAvro avro) {
        Double newScore = scoreByAction.get(avro.getActionType());

        if (existing.getScore() < newScore) {
            existing.setScore(newScore);
        }

        existing.setTimestamp(avro.getTimestamp());
    }

    public Double mapScore(ActionTypeAvro action) {
        return scoreByAction.get(action);
    }
}
