package ru.practicum.events.dto.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import ru.practicum.common.dto.event.CategoryDto;
import ru.practicum.common.dto.event.EventState;
import ru.practicum.common.dto.user.UserShortDto;

import java.time.LocalDateTime;

import static ru.practicum.common.core.constants.Format.DATE_TIME_PATTERN;

@Builder(toBuilder = true)
public record EventFullDto(
        Long id,

        String title,
        String annotation,
        String description,

        CategoryDto category,

        Boolean paid,

        EventState state,

        LocationDto location,

        @JsonFormat(pattern = DATE_TIME_PATTERN)
        LocalDateTime eventDate,

        @JsonFormat(pattern = DATE_TIME_PATTERN)
        LocalDateTime createdOn,

        @JsonFormat(pattern = DATE_TIME_PATTERN)
        LocalDateTime publishedOn,

        UserShortDto initiator,

        Integer participantLimit,

        Long confirmedRequests,

        Double rating,

        Boolean requestModeration
) {

}
