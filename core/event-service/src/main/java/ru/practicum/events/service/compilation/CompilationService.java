package ru.practicum.events.service.compilation;

import ru.practicum.events.dto.compilation.CompilationDto;
import ru.practicum.events.dto.compilation.NewCompilationDto;
import ru.practicum.events.dto.compilation.UpdateCompilationRequest;

import java.util.List;

public interface CompilationService {

    List<CompilationDto> getAll(Boolean pinned, int from, int size);

    CompilationDto getById(Long id);

    CompilationDto create(NewCompilationDto dto);

    CompilationDto update(Long compId, UpdateCompilationRequest dto);

    void delete(Long compId);

}