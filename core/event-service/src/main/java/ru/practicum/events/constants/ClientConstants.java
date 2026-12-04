package ru.practicum.events.constants;

import lombok.experimental.UtilityClass;

import java.time.LocalDateTime;

@UtilityClass
public class ClientConstants {
    public static final LocalDateTime DEFAULT_VIEW_STATS_START_DATE =
            LocalDateTime.of(2000, 1, 1, 0, 0, 0);
}
