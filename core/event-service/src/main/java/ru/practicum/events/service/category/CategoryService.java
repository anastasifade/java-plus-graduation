package ru.practicum.events.service.category;

import ru.practicum.common.dto.event.CategoryDto;
import ru.practicum.events.dto.category.NewCategoryDto;

import java.util.List;

public interface CategoryService {

    List<CategoryDto> getAll(int from, int size);

    CategoryDto getById(Long id);

    CategoryDto create(NewCategoryDto dto);

    CategoryDto update(Long id, NewCategoryDto dto);

    void delete(Long id);
}
