package ru.practicum.stats.collector.config;

import lombok.RequiredArgsConstructor;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.practicum.stats.collector.messaging.KafkaUserActionProducer;

import java.util.Properties;

@Configuration
@RequiredArgsConstructor
public class KafkaProducerConfig {

    private final KafkaCollectorConfig config;

    @Bean(destroyMethod = "close")
    public Producer<String, SpecificRecordBase> getProducer() {
        Properties properties = config.getProperties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, config.getBootstrapServers());
        return new KafkaProducer<>(config.getProperties());
    }

    @Bean(destroyMethod = "close")
    public KafkaUserActionProducer getKafkaProducer(Producer<String, SpecificRecordBase> rawProducer) {
        return new KafkaUserActionProducer(rawProducer, config.getTopics().getActions());
    }

}
