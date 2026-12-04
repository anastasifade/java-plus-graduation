package ru.practicum.events.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.common.dto.event.CategoryDto;
import ru.practicum.events.dto.category.NewCategoryDto;
import ru.practicum.events.model.Category;

@UtilityClass
public class CategoryMapper {

    public CategoryDto toDto(Category category) {
        return new CategoryDto(category.getId(), category.getName());
    }

    public Category toEntity(NewCategoryDto dto) {
        Category category = new Category();
        category.setName(dto.name().trim());
        return category;
    }
}