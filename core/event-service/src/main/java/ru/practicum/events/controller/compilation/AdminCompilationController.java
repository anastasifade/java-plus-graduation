package ru.practicum.events.controller.compilation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.dto.compilation.CompilationDto;
import ru.practicum.events.dto.compilation.NewCompilationDto;
import ru.practicum.events.dto.compilation.UpdateCompilationRequest;
import ru.practicum.events.service.compilation.CompilationOrchestrator;

@Loggable
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/compilations")
public class AdminCompilationController {
    private final CompilationOrchestrator compilationOrchestrator;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompilationDto create(@Valid @RequestBody NewCompilationDto dto) {
        return compilationOrchestrator.create(dto);
    }

    @DeleteMapping("/{compilationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long compilationId) {
        compilationOrchestrator.delete(compilationId);
    }

    @PatchMapping("/{compilationId}")
    public CompilationDto update(@PathVariable Long compilationId,
                                 @Valid @RequestBody UpdateCompilationRequest request) {
        return compilationOrchestrator.update(compilationId, request);
    }

}
