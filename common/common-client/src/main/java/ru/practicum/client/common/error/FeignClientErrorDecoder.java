package ru.practicum.client.common.error;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import ru.practicum.common.dto.error.ApiError;
import ru.practicum.common.exception.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class FeignClientErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder decoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        ApiError error = parseError(response);
        return switch (response.status()) {
            case 400 -> new BadRequestException("Could not process the request: " + error.message());
            case 404 -> new NotFoundException("Resource not found: " + error.message());
            case 409 -> new ConflictException("Conflict: " + error.message());
            case 418 -> new OutOfCoffeeException("Unexpected: " + error.message());
            case 422 -> new RequestProcessingException("Could not process the request: " + error.message());
            case 500, 501, 502, 503, 504 ->
                    new ServiceUnavailableException("Request could not be processed. Try again later.");
            default -> decoder.decode(methodKey, response);
        };
    }

    private ApiError parseError(Response response) {
        ApiError error;

        try (InputStream bodyIs = response.body()
                .asInputStream()) {
            ObjectMapper mapper = new ObjectMapper();
            error = mapper.readValue(bodyIs, ApiError.class);
            log.warn("Feign client error. Status: {}. Details: {}.", response.status(), error);
        } catch (IOException e) {
            log.warn("Failed to parse client error response body.");
            error = new ApiError(List.of(),
                    "Failed to parse error",
                    "Unknown reason",
                    HttpStatus.valueOf(response.status()));
        }

        return error;
    }
}
