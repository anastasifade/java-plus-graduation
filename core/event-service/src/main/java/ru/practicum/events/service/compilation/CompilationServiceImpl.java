package ru.practicum.events.service.compilation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.exception.NotFoundException;
import ru.practicum.events.dto.compilation.CompilationDto;
import ru.practicum.events.dto.compilation.NewCompilationDto;
import ru.practicum.events.dto.compilation.UpdateCompilationRequest;
import ru.practicum.events.mapper.CompilationMapper;
import ru.practicum.events.mapper.EventMapper;
import ru.practicum.events.model.Compilation;
import ru.practicum.events.model.Event;
import ru.practicum.events.repository.CompilationRepository;
import ru.practicum.events.repository.EventRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompilationServiceImpl implements CompilationService {

    private final CompilationRepository compilationRepository;
    private final EventRepository eventRepository;

    @Override
    public List<CompilationDto> getAll(Boolean pinned, int from, int size) {
        List<Long> ids = compilationRepository.findIdsForPageByPinned(pinned, from, size);
        List<Compilation> compilations = compilationRepository.findByIds(ids)
                .stream()
                .sorted(Comparator.comparingLong(Compilation::getId))
                .toList();

        Map<Long, List<EventShortDto>> eventsByCompilation = mapEvents(compilations);

        return compilations.stream()
                .map(compilation ->
                        CompilationMapper.toDto(compilation, eventsByCompilation.getOrDefault(compilation.getId(),
                                List.of())))
                .toList();
    }

    @Override
    public CompilationDto getById(Long id) {
        Compilation compilation = findById(id);
        return CompilationMapper.toDto(compilation, mapEventsForCompilation(compilation));
    }

    @Override
    @Transactional
    public CompilationDto create(NewCompilationDto dto) {
        List<Event> events = dto.events() == null ? List.of() : getEvents(dto.events());
        Compilation compilation = CompilationMapper.toEntity(dto, events);

        compilationRepository.save(compilation);

        log.info("New compilation created: {}.", compilation);
        return CompilationMapper.toDto(compilation, mapEventsForCompilation(compilation));
    }

    @Override
    @Transactional
    public CompilationDto update(Long compId, UpdateCompilationRequest dto) {
        Compilation compilation = findById(compId);
        List<Event> events = dto.events() == null ? null : getEvents(dto.events());

        CompilationMapper.updateEntity(dto, events, compilation);
        compilationRepository.save(compilation);

        log.info("Compilation updated: {}.", compilation);
        return CompilationMapper.toDto(compilation, mapEventsForCompilation(compilation));
    }

    @Override
    @Transactional
    public void delete(Long compId) {
        if (!compilationRepository.existsById(compId)) {
            log.info("Compilation [id={}] not found. No compilations deleted.", compId);
            return;
        }
        compilationRepository.deleteById(compId);
        log.info("Compilation [id={}] deleted.", compId);
    }

    private Compilation findById(Long id) {
        return compilationRepository.findById(id).orElseThrow(() ->
                new NotFoundException(String.format("Compilation [id=%d] not found.", id)));
    }

    private List<Event> getEvents(Set<Long> ids) {
        List<Event> events = eventRepository.findAllById(ids);

        if (events.size() != ids.size()) {
            Set<Long> foundIds = events.stream()
                    .map(Event::getId)
                    .collect(Collectors.toSet());

            Set<Long> missingIds = ids.stream()
                    .filter(id -> !foundIds.contains(id))
                    .collect(Collectors.toSet());

            throw new NotFoundException(String.format("Some of the events were not found: %s.", events));
        }

        return events;
    }

    private Map<Long, List<EventShortDto>> mapEvents(List<Compilation> compilations) {
        return compilations.stream()
                .collect(Collectors.toMap(Compilation::getId, this::mapEventsForCompilation));
    }

    private List<EventShortDto> mapEventsForCompilation(Compilation compilation) {
        return compilation.getEvents()
                .stream()
                .map(EventMapper::toShortDto)
                .toList();
    }
}
