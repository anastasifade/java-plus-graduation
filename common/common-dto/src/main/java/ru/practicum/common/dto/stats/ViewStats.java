package ru.practicum.common.dto.stats;

public record ViewStats(
        String app,
        String uri,
        Long hits
) {
}
