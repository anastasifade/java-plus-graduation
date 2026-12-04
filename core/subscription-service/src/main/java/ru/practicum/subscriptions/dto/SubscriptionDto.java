package ru.practicum.subscriptions.dto;

import ru.practicum.common.dto.user.UserShortDto;

import java.time.LocalDateTime;

public record SubscriptionDto(
        Long id,
        UserShortDto subscriber,
        UserShortDto author,
        LocalDateTime createdAt
) {
}
