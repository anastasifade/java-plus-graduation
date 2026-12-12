package ru.practicum.stats.analyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import ru.practicum.stats.analyzer.runner.EventSimilarityProcessor;
import ru.practicum.stats.analyzer.runner.UserActionProcessor;

@SpringBootApplication
@ConfigurationPropertiesScan
@ComponentScan(basePackages = {"ru.practicum.stats.analyzer", "ru.practicum.common"})
public class AnalyzerApp {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(AnalyzerApp.class, args);
        startUserActionThread(context);
        startEventSimilarityThread(context);
    }

    private static void startUserActionThread(ConfigurableApplicationContext context) {
        final UserActionProcessor processor = context.getBean(UserActionProcessor.class);
        Thread userActionThread = new Thread(processor);
        userActionThread.setName("UserActionProcessorThread");
        userActionThread.start();
    }

    private static void startEventSimilarityThread(ConfigurableApplicationContext context) {
        final EventSimilarityProcessor processor = context.getBean(EventSimilarityProcessor.class);
        Thread eventSimilarityThread = new Thread(processor);
        eventSimilarityThread.setName("tEventSimilarityProcessorThread");
        eventSimilarityThread.start();
    }
}
