package ru.practicum.common.exception;

public class OutOfCoffeeException extends RuntimeException {
    public OutOfCoffeeException(String message) {
        super(message);
    }
}
