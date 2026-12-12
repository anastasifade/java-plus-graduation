package ru.practicum.stats.aggregator.runner;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.stats.avro.EventSimilarityAvro;
import ru.practicum.ewm.stats.avro.UserActionAvro;
import ru.practicum.stats.aggregator.config.KafkaAggregatorTopics;
import ru.practicum.stats.aggregator.messaging.KafkaEventSimilarityProducer;
import ru.practicum.stats.aggregator.service.AggregationService;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public final class AggregationStarter {

    private static final Duration CONSUME_ATTEMPT_TIMEOUT = Duration.ofMillis(1000);

    private final Consumer<String, SpecificRecordBase> consumer;
    private final KafkaEventSimilarityProducer producer;
    private final KafkaAggregatorTopics topics;
    private final AggregationService service;

    private static final Map<TopicPartition, OffsetAndMetadata> currentOffsets = new HashMap<>();

    public void run() {
        Runtime.getRuntime().addShutdownHook(new Thread(consumer::wakeup));
        try {
            consumer.subscribe(List.of(topics.getActions()));
            while (true) {
                ConsumerRecords<String, SpecificRecordBase> records = consumer.poll(CONSUME_ATTEMPT_TIMEOUT);

                int count = 0;
                for (ConsumerRecord<String, SpecificRecordBase> record : records) {
                    handle(record);
                    manageOffsets(record, count);
                    count++;
                }
                consumer.commitAsync();
            }
        } catch (WakeupException ignored) {
        } catch (Exception e) {
            log.error("Unexpected exception while handling user actions.", e);
        } finally {
            try {
                consumer.commitSync(currentOffsets);
            } finally {
                log.info("Closing consumer.");
                consumer.close();
                producer.close();
                log.info("Closing producer.");
            }
        }
    }

    private void manageOffsets(ConsumerRecord<String, SpecificRecordBase> record, int count) {
        currentOffsets.put(
                new TopicPartition(record.topic(), record.partition()),
                new OffsetAndMetadata(record.offset() + 1)
        );

        if (count % 10 == 0) {
            consumer.commitAsync(currentOffsets, (offsets, exception) -> {
                if (exception != null) {
                    log.warn("Error when commiting offsets: {}", offsets, exception);
                }
            });
        }
    }

    private void handle(ConsumerRecord<String, SpecificRecordBase> record) {
        log.info("Handling record: topic = {}, partition = {}, offset = {}, value = {}.",
                record.topic(), record.partition(), record.offset(), record.value());

        if (!(record.value() instanceof UserActionAvro action)) {
            log.error("Unknown message type.");
            return;
        }

        List<EventSimilarityAvro> eventsSimilarity = service.handle(action);
        if (eventsSimilarity.isEmpty()) {
            log.info("No changes made to event similarity.");
            return;
        }

        log.info("Event similarity updated, sending to Kafka.");
        eventsSimilarity.forEach(producer::send);
    }
}
