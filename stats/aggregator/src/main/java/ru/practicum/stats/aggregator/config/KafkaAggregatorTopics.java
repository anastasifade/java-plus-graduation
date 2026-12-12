package ru.practicum.stats.aggregator.config;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KafkaAggregatorTopics {
    private String actions;
    private String similarity;
}
