package ru.practicum.events.dto.compilation;

import jakarta.validation.constraints.Size;
import ru.practicum.common.validation.NullOrNotBlank;

import java.util.Set;

import static ru.practicum.events.constants.DomainConstants.MAX_TITLE;

public record UpdateCompilationRequest(
        Set<Long> events,

        Boolean pinned,

        @NullOrNotBlank(message = "Cannot change compilation title to a blank value.")
        @Size(max = MAX_TITLE, message = "Compilation title cannot be over 50 symbols.")
        String title
) {

}
