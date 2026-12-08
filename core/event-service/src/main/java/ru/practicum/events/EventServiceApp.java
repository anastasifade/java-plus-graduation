package ru.practicum.events;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableFeignClients(basePackages = {"ru.practicum.events", "ru.practicum.client.common"})
@SpringBootApplication
@ComponentScan(basePackages = {"ru.practicum.events", "ru.practicum.common", "ru.practicum.client.common"})
public class EventServiceApp {
    public static void main(String[] args) {
        SpringApplication.run(EventServiceApp.class, args);
    }
}
