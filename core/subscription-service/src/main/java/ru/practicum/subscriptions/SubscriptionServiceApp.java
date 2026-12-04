package ru.practicum.subscriptions;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableFeignClients(basePackages = {"ru.practicum.subscriptions", "ru.practicum.client.common"})
@SpringBootApplication
@ComponentScan(basePackages = {"ru.practicum.subscriptions", "ru.practicum.common", "ru.practicum.client.common"})
public class SubscriptionServiceApp {
    public static void main(String[] args) {
        SpringApplication.run(SubscriptionServiceApp.class, args);
    }
}
