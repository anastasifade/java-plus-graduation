package ru.practicum.stats.analyzer.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.ewm.stats.proto.RecommendedEventProto;
import ru.practicum.stats.analyzer.dto.EventScore;

@UtilityClass
public class RecommendationMapper {

    public RecommendedEventProto toProto(EventScore dto) {
        return RecommendedEventProto.newBuilder()
                .setEventId(dto.event())
                .setScore(dto.score())
                .build();
    }

}
