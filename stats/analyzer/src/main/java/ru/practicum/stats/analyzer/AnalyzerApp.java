package ru.practicum.stats.analyzer;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@ComponentScan(basePackages = {"ru.practicum.stats.analyzer", "ru.practicum.common"})
public class AnalyzerApp {
    public static void main(String[] args) {

    }
}
