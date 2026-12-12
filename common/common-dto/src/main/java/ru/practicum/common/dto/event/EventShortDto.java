package ru.practicum.common.dto.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import ru.practicum.common.dto.user.UserShortDto;

import java.time.LocalDateTime;

import static ru.practicum.common.core.constants.Format.DATE_TIME_PATTERN;

@Builder(toBuilder = true)
public record EventShortDto(
        Long id,

        String title,

        String annotation,

        CategoryDto category,

        Boolean paid,

        @JsonFormat(pattern = DATE_TIME_PATTERN)
        LocalDateTime eventDate,

        UserShortDto initiator,

        Long confirmedRequests,

        Double rating
) {

}
