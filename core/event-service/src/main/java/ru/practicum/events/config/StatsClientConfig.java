package ru.practicum.events.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.practicum.stats.client.analyzer.AnalyzerClient;
import ru.practicum.stats.client.collector.CollectorClient;

@Configuration
public class StatsClientConfig {

    @Bean
    public CollectorClient getCollectorClient() {
        return new CollectorClient();
    }

    @Bean
    public AnalyzerClient getAnalyzerClient() {
        return new AnalyzerClient();
    }
}
