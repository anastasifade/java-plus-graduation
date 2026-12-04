package ru.practicum.client.common.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import ru.practicum.common.exception.BusinessException;
import ru.practicum.common.exception.ServiceUnavailableException;

@Slf4j
@Component
public class UserClientFallbackFactory implements FallbackFactory<UserClient> {
    @Override
    public UserClient create(Throwable cause) {
        if (cause instanceof BusinessException be) {
            throw be;
        }

        return userId -> {
            log.warn("User service unavailable.");
            throw new ServiceUnavailableException("Couldn't fetch user details. Try again later.");
        };
    }
}
