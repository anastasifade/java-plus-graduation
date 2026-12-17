package ru.practicum.common.core.constants;

import java.time.Duration;

public final class KafkaConstants {

    public static final Duration KAFKA_PRODUCER_CLOSING_TIME = Duration.ofMillis(5000);

    private KafkaConstants() {
    }

}
