package ru.practicum.events.mapper;

import ru.practicum.common.dto.event.CategoryDto;
import ru.practicum.events.dto.category.NewCategoryDto;
import ru.practicum.events.model.Category;

public final class CategoryMapper {

    private CategoryMapper() {
    }

    public static CategoryDto toDto(Category category) {
        return new CategoryDto(category.getId(), category.getName());
    }

    public static Category toEntity(NewCategoryDto dto) {
        Category category = new Category();
        category.setName(dto.name().trim());
        return category;
    }
}