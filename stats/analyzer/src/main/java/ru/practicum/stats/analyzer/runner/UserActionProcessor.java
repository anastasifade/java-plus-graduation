package ru.practicum.stats.analyzer.runner;

import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;
import ru.practicum.common.logging.Loggable;
import ru.practicum.ewm.stats.avro.UserActionAvro;
import ru.practicum.stats.analyzer.config.KafkaAnalyzerClientConfig;
import ru.practicum.stats.analyzer.config.KafkaAnalyzerTopics;
import ru.practicum.stats.analyzer.service.UserActionService;

import java.time.Duration;
import java.util.List;

@Slf4j
@Loggable
@Component
public class UserActionProcessor extends BaseProcessor {

    private static final Duration CONSUME_ATTEMPT_TIMEOUT = Duration.ofMillis(1000);

    private final UserActionService service;

    public UserActionProcessor(KafkaAnalyzerClientConfig config,
                               KafkaAnalyzerTopics topics,
                               UserActionService service) {
        super(config.getActionsConsumer(), List.of(topics.getActions()), CONSUME_ATTEMPT_TIMEOUT);
        this.service = service;
    }

    @Override
    protected void handle(ConsumerRecord<String, SpecificRecordBase> record) {
        log.info("Handling record: topic = {}, partition = {}, offset = {}, value = {}.",
                record.topic(), record.partition(), record.offset(), record.value());

        if (!(record.value() instanceof UserActionAvro action)) {
            log.error("Unknown record type. No actions performed.");
            return;
        }

        service.register(action);
    }

}
