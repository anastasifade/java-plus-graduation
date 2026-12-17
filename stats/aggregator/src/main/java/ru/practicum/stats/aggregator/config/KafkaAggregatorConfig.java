package ru.practicum.stats.aggregator.config;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@Getter(value = AccessLevel.PACKAGE)
@AllArgsConstructor
@ConfigurationProperties(prefix = "kafka")
public class KafkaAggregatorConfig {
    private String bootstrapServers;
    private Map<String, String> producer;
    private Map<String, String> consumer;
    private KafkaAggregatorTopics topics;
}
