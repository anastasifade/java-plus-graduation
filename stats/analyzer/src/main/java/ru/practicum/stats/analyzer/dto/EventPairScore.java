package ru.practicum.stats.analyzer.dto;

import lombok.Builder;

@Builder(toBuilder = true)
public record EventPairScore(
        Long viewedEvent,
        Long comparedEvent,
        Double score
) {
}
