package ru.practicum.common.exception;

public class InvalidRequestParams extends RuntimeException {
    public InvalidRequestParams(String message) {
        super(message);
    }
}
