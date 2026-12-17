package ru.practicum.common.dto.analyzer;

public record RecommendationsRequest(
        long userId,
        int maxResults
) {
}
