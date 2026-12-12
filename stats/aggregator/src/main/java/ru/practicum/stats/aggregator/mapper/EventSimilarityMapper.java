package ru.practicum.stats.aggregator.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.ewm.stats.avro.EventSimilarityAvro;
import ru.practicum.stats.aggregator.domain.EventSimilarity;

import java.time.Instant;

@UtilityClass
public class EventSimilarityMapper {

    public EventSimilarityAvro toAvro(EventSimilarity similarity, Instant timestamp) {
        return new EventSimilarityAvro().newBuilder()
                .setEventA(similarity.eventA().id())
                .setEventB(similarity.eventB().id())
                .setScore(similarity.score())
                .setTimestamp(timestamp)
                .build();
    }

}
