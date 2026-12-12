package ru.practicum.stats.analyzer.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.ewm.stats.avro.EventSimilarityAvro;
import ru.practicum.stats.analyzer.model.EventSimilarity;

@UtilityClass
public class EventSimilarityMapper {

    public EventSimilarity toSimilarity(EventSimilarityAvro avro) {
        EventSimilarity similarity = new EventSimilarity();

        similarity.setFirstEvent(Math.min(avro.getEventA(), avro.getEventB()));
        similarity.setSecondEvent(Math.max(avro.getEventA(), avro.getEventB()));

        similarity.setScore(avro.getScore());
        similarity.setTimestamp(avro.getTimestamp());

        return similarity;
    }

    public void updateSimilarity(EventSimilarity existing, EventSimilarityAvro request) {
        existing.setScore(request.getScore());
        existing.setTimestamp(request.getTimestamp());
    }


}
