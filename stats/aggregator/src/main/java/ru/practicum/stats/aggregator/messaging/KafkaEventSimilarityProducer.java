package ru.practicum.stats.aggregator.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import ru.practicum.ewm.stats.avro.EventSimilarityAvro;

import java.util.concurrent.Future;

import static ru.practicum.common.core.constants.KafkaConstants.KAFKA_PRODUCER_CLOSING_TIME;

@Slf4j
@RequiredArgsConstructor
public class KafkaEventSimilarityProducer implements AutoCloseable {

    private final Producer<String, SpecificRecordBase> producer;
    private final String eventSimilarityTopic;

    public Future<RecordMetadata> send(EventSimilarityAvro msg) {
        log.debug("Writing event similarity to Kafka: topic = {}, message = {}", eventSimilarityTopic, msg);
        return send(eventSimilarityTopic, msg);
    }

    private Future<RecordMetadata> send(String topic, SpecificRecordBase msg) {
        return producer.send(new ProducerRecord<>(topic, msg));
    }

    @Override
    public void close() {
        producer.flush();
        producer.close(KAFKA_PRODUCER_CLOSING_TIME);
        log.info("Kafka producer closed.");
    }
}
