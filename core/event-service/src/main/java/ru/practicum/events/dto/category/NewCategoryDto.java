package ru.practicum.events.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import static ru.practicum.events.constants.DomainConstants.MAX_TITLE;

public record NewCategoryDto(
        @NotBlank(message = "Category name cannot be blank.")
        @Size(max = MAX_TITLE, message = "Category name cannot be over 50 symbols.")
        String name) {
}