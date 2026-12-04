package ru.practicum.stats.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.practicum.common.dto.stats.EndpointHit;
import ru.practicum.common.dto.stats.ViewStats;
import ru.practicum.common.logging.Loggable;
import ru.practicum.stats.dto.StatsRequest;
import ru.practicum.common.exception.InvalidRequestParams;
import ru.practicum.stats.service.StatsService;

import java.time.LocalDateTime;
import java.util.List;

import static ru.practicum.common.core.constants.Format.DATE_TIME_PATTERN;

@Loggable
@RestController
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/stats")
    @ResponseStatus(HttpStatus.OK)
    public List<ViewStats> getStats(
            @RequestParam
            @DateTimeFormat(pattern = DATE_TIME_PATTERN)
            LocalDateTime start,

            @RequestParam
            @DateTimeFormat(pattern = DATE_TIME_PATTERN)
            LocalDateTime end,

            @RequestParam(required = false)
            List<String> uris,

            @RequestParam(defaultValue = "false")
            boolean unique) {
        if (start.isAfter(end)) {
            throw new InvalidRequestParams("Start date must be before end date.");
        }
        StatsRequest request = new StatsRequest(start, end, uris, unique);
        return statsService.getStats(request);
    }

    @PostMapping("/hit")
    @ResponseStatus(HttpStatus.CREATED)
    public void saveStat(@Valid @RequestBody EndpointHit endpointHit) {
        statsService.saveHit(endpointHit);
    }
}
