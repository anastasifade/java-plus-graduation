package ru.practicum.common.dto.subscription;

import java.util.List;

public record SubscriptionIds(
        Long subscriberId,
        List<Long> subscriptionIds
) {
}
