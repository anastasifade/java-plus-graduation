package ru.practicum.events.dto.compilation;

import lombok.Builder;
import ru.practicum.common.dto.event.EventShortDto;

import java.util.List;

@Builder(toBuilder = true)
public record CompilationDto(
        Long id,
        String title,
        List<EventShortDto> events,
        Boolean pinned
) {
}
