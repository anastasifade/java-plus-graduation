package ru.practicum.stats.service;

import ru.practicum.common.dto.stats.EndpointHit;
import ru.practicum.common.dto.stats.ViewStats;
import ru.practicum.stats.dto.StatsRequest;

import java.util.List;

public interface StatsService {
    List<ViewStats> getStats(StatsRequest request);

    void saveHit(EndpointHit hit);
}
