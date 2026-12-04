package ru.practicum.events.service.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.common.dto.event.CategoryDto;
import ru.practicum.common.exception.ConflictException;
import ru.practicum.common.exception.NotFoundException;
import ru.practicum.common.logging.Loggable;
import ru.practicum.events.dto.category.NewCategoryDto;
import ru.practicum.events.mapper.CategoryMapper;
import ru.practicum.events.model.Category;
import ru.practicum.events.repository.CategoryRepository;
import ru.practicum.events.repository.EventRepository;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Loggable
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final EventRepository eventRepository;

    @Override
    public List<CategoryDto> getAll(int from, int size) {
        return categoryRepository.findAll(from, size)
                .stream()
                .map(CategoryMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryDto getById(Long id) {
        Category category = findCategoryById(id);
        return CategoryMapper.toDto(category);
    }

    @Override
    @Transactional
    public CategoryDto create(NewCategoryDto dto) {
        validateName(dto.name().trim());

        Category category = CategoryMapper.toEntity(dto);
        Category saved = categoryRepository.save(category);
        log.info("New category created. Id: {}, name: {}.", saved.getId(), saved.getName());
        return CategoryMapper.toDto(saved);
    }

    @Override
    @Transactional
    public CategoryDto update(Long id, NewCategoryDto dto) {
        Category category = findCategoryById(id);

        String name = dto.name().trim();
        if (!category.getName().equalsIgnoreCase(name)) {
            validateName(name);
        }

        category.setName(name);
        Category updated = categoryRepository.save(category);
        log.info("Category [id={}] name updated to: {}.", updated.getId(), updated.getName());
        return CategoryMapper.toDto(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            log.info("Category [id={}] not found. No category deleted.", id);
            return;
        }

        if (eventRepository.existsByCategoryId(id)) {
            throw new ConflictException("Cannot delete category assigned to an existing event.");
        }

        categoryRepository.deleteById(id);
        log.info("Category [id={}] deleted.", id);
    }

    private Category findCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(String.format("Category [id=%d] not found.", id)));
    }

    private void validateName(String name) {
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException(String.format("Category [%s] already exists.", name));
        }
    }
}