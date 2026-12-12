package ru.practicum.stats.analyzer.runner;

import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;
import ru.practicum.common.logging.Loggable;
import ru.practicum.ewm.stats.avro.EventSimilarityAvro;
import ru.practicum.stats.analyzer.config.KafkaAnalyzerClientConfig;
import ru.practicum.stats.analyzer.config.KafkaAnalyzerTopics;
import ru.practicum.stats.analyzer.service.EventSimilarityService;

import java.time.Duration;
import java.util.List;

@Slf4j
@Loggable
@Component
public class EventSimilarityProcessor extends BaseProcessor {

    private static final Duration CONSUME_ATTEMPT_TIMEOUT = Duration.ofMillis(1000);

    private final EventSimilarityService service;

    public EventSimilarityProcessor(KafkaAnalyzerClientConfig config,
                                    KafkaAnalyzerTopics topics,
                                    EventSimilarityService service) {
        super(config.getSimilarityConsumer(), List.of(topics.getSimilarity()), CONSUME_ATTEMPT_TIMEOUT);
        this.service = service;
    }

    @Override
    protected void handle(ConsumerRecord<String, SpecificRecordBase> record) {
        log.info("Handling record: topic = {}, partition = {}, offset = {}, value = {}.",
                record.topic(), record.partition(), record.offset(), record.value());

        if (!(record.value() instanceof EventSimilarityAvro similarity)) {
            log.error("Unknown record type. No actions performed.");
            return;
        }

        service.register(similarity);
    }
}
