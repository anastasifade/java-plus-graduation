package ru.practicum.requests;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableFeignClients(basePackages = {"ru.practicum.requests", "ru.practicum.client.common"})
@SpringBootApplication
@ComponentScan(basePackages = {"ru.practicum.requests", "ru.practicum.common", "ru.practicum.client.common"})
public class RequestServiceApp {
    public static void main(String[] args) {
        SpringApplication.run(RequestServiceApp.class, args);
    }
}
