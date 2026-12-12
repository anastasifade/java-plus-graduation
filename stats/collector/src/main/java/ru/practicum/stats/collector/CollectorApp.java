package ru.practicum.stats.collector;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@ComponentScan(basePackages = {"ru.practicum.stats.collector", "ru.practicum.common"})
public class CollectorApp {

    public static void main(String[] args) {
        SpringApplication.run(CollectorApp.class, args);
    }
}
