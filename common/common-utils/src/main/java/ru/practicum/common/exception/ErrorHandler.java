package ru.practicum.common.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.practicum.common.dto.error.ApiError;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handle(NotFoundException e) {
        log.warn("Not found: {}", e.getMessage());
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(), "Object not found", HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handle(ConflictException e) {
        log.warn("Conflict: {}", e.getMessage());
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(), "Conflict", HttpStatus.CONFLICT);

    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiError handle(ForbiddenException e) {
        log.warn("Authorization failed: {}.", e.getMessage());
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(),
                "Authorization failure", HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handle(BadRequestException e) {
        log.warn("Bad request: {}", e.getMessage());
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(), "Bad request", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ApiError handle(RequestProcessingException e) {
        log.warn("Failed to process request: {}", e.getMessage());
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(),
                "Unprocessable request", HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handle(InvalidRequestParams e) {
        log.warn("Invalid request parameters: {}.", e.getMessage());
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(), "Invalid request",
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ApiError handle(ServiceUnavailableException e) {
        log.warn(e.getMessage());
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(),
                "Service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handle(MethodArgumentNotValidException e) {
        log.warn("Validation error: {}", e.getMessage());
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(),
                "Invalid request data", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handle(MissingServletRequestParameterException e) {
        log.warn("Missing required param: {}", e.getMessage());
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(),
                "missing required request param", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handle(MissingRequestHeaderException e) {
        log.warn("Missing request header: {}", e.getMessage());
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(),
                "missing request header", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.I_AM_A_TEAPOT)
    public ApiError handle(OutOfCoffeeException e) {
        log.error("Unexpected exception.", e);
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(),
                "out of coffee", HttpStatus.I_AM_A_TEAPOT);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiError handle(Throwable e) {
        log.error("Unexpected error", e);
        return new ApiError(List.of(e.getStackTrace()), e.getMessage(),
                "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);
    }
}