package ru.practicum.common.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Aspect
@Component
public class LoggingAspect {
    @Around("@annotation(ru.practicum.common.logging.Loggable) " +
            "|| @within(ru.practicum.common.logging.Loggable)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        log.info("Entering method: {}.", joinPoint.getSignature());
        if (joinPoint.getArgs() != null) {
            List<Object> args = Arrays.stream(joinPoint.getArgs()).map(arg -> {
                if (arg == null) return "null";
                return arg;
            }).toList();
            log.info("Request params: {}.", args);
        }
        Object result = joinPoint.proceed();
        log.info("Exiting method: {}.", joinPoint.getSignature());
        log.info("Response: {}.", result);

        return result;
    }
}
