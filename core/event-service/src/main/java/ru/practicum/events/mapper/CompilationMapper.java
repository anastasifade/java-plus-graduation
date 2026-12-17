package ru.practicum.events.mapper;

import jakarta.annotation.Nullable;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.events.dto.compilation.CompilationDto;
import ru.practicum.events.dto.compilation.NewCompilationDto;
import ru.practicum.events.dto.compilation.UpdateCompilationRequest;
import ru.practicum.events.model.Compilation;
import ru.practicum.events.model.Event;

import java.util.List;

public final class CompilationMapper {

    private CompilationMapper() {
    }

    public static CompilationDto toDto(Compilation compilation, List<EventShortDto> events) {
        return new CompilationDto(compilation.getId(),
                compilation.getTitle(),
                events,
                compilation.getPinned());
    }

    public static CompilationDto addStats(CompilationDto dto, List<EventShortDto> enrichedEvents) {
        return dto.toBuilder()
                .events(enrichedEvents)
                .build();
    }

    public static Compilation toEntity(NewCompilationDto dto,
                                       List<Event> events) {
        Compilation compilation = new Compilation();
        compilation.setTitle(dto.title());
        compilation.setPinned(dto.pinned());
        compilation.setEvents(events);
        return compilation;
    }


    public static void updateEntity(UpdateCompilationRequest dto,
                                    @Nullable List<Event> events,
                                    Compilation compilation) {
        if (dto.title() != null) {
            compilation.setTitle(dto.title().trim());
        }

        if (dto.pinned() != null) {
            compilation.setPinned(dto.pinned());
        }

        if (events != null) {
            compilation.setEvents(events);
        }
    }
}