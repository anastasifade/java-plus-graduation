package ru.practicum.requests.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.practicum.stats.client.collector.CollectorClient;

@Configuration
public class StatsClientConfig {
    @Bean
    public CollectorClient getCollectorClient() {
        return new CollectorClient();
    }
}
