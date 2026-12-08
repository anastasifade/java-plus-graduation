package ru.practicum.events.service.compilation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.dto.compilation.CompilationDto;
import ru.practicum.events.dto.compilation.NewCompilationDto;
import ru.practicum.events.dto.compilation.UpdateCompilationRequest;
import ru.practicum.events.mapper.CompilationMapper;
import ru.practicum.events.service.event.EventEnricher;

import java.util.List;

@Loggable
@Service
@RequiredArgsConstructor
public class CompilationOrchestrator {

    private final EventEnricher enricher;
    private final CompilationService service;

    public List<CompilationDto> getAll(Boolean pinned, int from, int size) {
        List<CompilationDto> compilations = service.getAll(pinned, from, size);
        return enrich(compilations);
    }

    public CompilationDto getById(Long id) {
        CompilationDto compilation = service.getById(id);
        return enrich(compilation);
    }

    public CompilationDto create(NewCompilationDto dto) {
        CompilationDto compilation = service.create(dto);
        return enrich(compilation);
    }

    public CompilationDto update(Long compId, UpdateCompilationRequest dto) {
        CompilationDto compilation = service.update(compId, dto);
        return enrich(compilation);
    }

    public void delete(Long compId) {
        service.delete(compId);
    }

    private List<CompilationDto> enrich(List<CompilationDto> compilations) {
        return compilations.stream()
                .map(this::enrich)
                .toList();
    }

    private CompilationDto enrich(CompilationDto compilation) {
        List<EventShortDto> events = enricher.enrichShort(compilation.events());
        return CompilationMapper.addStats(compilation, events);
    }

}
