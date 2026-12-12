package ru.practicum.events.mapper;

import jakarta.annotation.Nullable;
import ru.practicum.common.dto.event.EventInternalDto;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.dto.event.EventState;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.events.dto.event.*;
import ru.practicum.events.model.Category;
import ru.practicum.events.model.Event;
import ru.practicum.events.model.Initiator;
import ru.practicum.events.model.Location;

import java.time.LocalDateTime;

public final class EventMapper {

    private EventMapper() {
    }

    public static EventFullDto toFullDto(Event event) {
        LocationDto location = event.getLocation() != null ?
                new LocationDto(event.getLocation().getLat(), event.getLocation().getLon()) : null;

        return EventFullDto.builder()
                .id(event.getId())
                .title(event.getTitle())
                .annotation(event.getAnnotation())
                .description(event.getDescription())
                .category(CategoryMapper.toDto(event.getCategory()))
                .paid(event.getPaid())
                .state(event.getState())
                .location(location)
                .eventDate(event.getEventDate())
                .createdOn(event.getCreatedOn())
                .publishedOn(event.getPublishedOn())
                .initiator(toInitiatorDto(event.getInitiator()))
                .participantLimit(event.getParticipantLimit())
                .requestModeration(event.getRequestModeration())
                .build();
    }

    public static EventFullDto addStats(EventFullDto dto, EventStatistics stats) {
        return dto.toBuilder()
                .confirmedRequests(stats.confirmedRequests())
                .rating(stats.rating())
                .build();
    }

    public static EventShortDto toShortDto(Event event) {
        return EventShortDto.builder()
                .id(event.getId())
                .title(event.getTitle())
                .annotation(event.getAnnotation())
                .category(CategoryMapper.toDto(event.getCategory()))
                .paid(event.getPaid())
                .eventDate(event.getEventDate())
                .initiator(toInitiatorDto(event.getInitiator()))
                .build();
    }

    public static EventShortDto addStats(EventShortDto dto, EventStatistics stats) {
        return dto.toBuilder()
                .confirmedRequests(stats.confirmedRequests())
                .rating(stats.rating())
                .build();
    }

    public static EventShortDto fullToShort(EventFullDto dto) {
        return EventShortDto.builder()
                .id(dto.id())
                .title(dto.title())
                .annotation(dto.annotation())
                .category(dto.category())
                .paid(dto.paid())
                .eventDate(dto.eventDate())
                .initiator(dto.initiator())
                .confirmedRequests(dto.confirmedRequests())
                .rating(dto.rating())
                .build();
    }

    public static EventInternalDto toInternalDto(Event event) {
        return new EventInternalDto(event.getId(),
                event.getInitiator().getInitiatorId(),
                event.getRequestModeration(),
                event.getParticipantLimit(),
                event.getState());
    }

    public static Event toEntity(NewEventDto dto, Category category, UserShortDto initiator) {
        return Event.builder()
                .title(dto.title().trim())
                .annotation(dto.annotation().trim())
                .description(dto.description())
                .category(category)
                .eventDate(dto.eventDate())
                .state(EventState.PENDING)
                .initiator(new Initiator(initiator.id(), initiator.name()))
                .location(dto.location() == null ? null : new Location(dto.location().lat(), dto.location().lon()))
                .paid(dto.paid())
                .participantLimit(dto.participantLimit())
                .requestModeration(dto.requestModeration() == null || dto.requestModeration())
                .createdOn(LocalDateTime.now())
                .build();
    }

    public static void updateEntity(Event event, UpdateEventAdminRequest dto, @Nullable Category category) {
        if (dto.title() != null) {
            event.setTitle(dto.title().trim());
        }

        if (dto.annotation() != null) {
            event.setAnnotation(dto.annotation().trim());
        }

        if (dto.description() != null) {
            event.setDescription(dto.description().trim());
        }

        if (category != null) {
            event.setCategory(category);
        }

        if (dto.eventDate() != null) {
            event.setEventDate(dto.eventDate());
        }

        if (dto.location() != null) {
            event.setLocation(new Location(dto.location().lat(), dto.location().lon()));
        }

        if (dto.paid() != null) {
            event.setPaid(dto.paid());
        }

        if (dto.participantLimit() != null) {
            event.setParticipantLimit(dto.participantLimit());
        }

        if (dto.requestModeration() != null) {
            event.setRequestModeration(dto.requestModeration());
        }
    }

    public static void updateEntity(UpdateEventUserRequest dto, Event event, @Nullable Category category) {
        if (dto.title() != null) {
            event.setTitle(dto.title().trim());
        }

        if (dto.annotation() != null) {
            event.setAnnotation(dto.annotation().trim());
        }

        if (dto.description() != null) {
            event.setDescription(dto.description().trim());
        }

        if (category != null) {
            event.setCategory(category);
        }

        if (dto.eventDate() != null) {
            event.setEventDate(dto.eventDate());
        }

        if (dto.location() != null) {
            event.setLocation(new Location(dto.location().lat(), dto.location().lon()));
        }

        if (dto.paid() != null) {
            event.setPaid(dto.paid());
        }

        if (dto.participantLimit() != null) {
            event.setParticipantLimit(dto.participantLimit());
        }

        if (dto.requestModeration() != null) {
            event.setRequestModeration(dto.requestModeration());
        }

        switch (dto.stateAction()) {
            case null -> {
            }
            case SEND_TO_REVIEW -> event.setState(EventState.PENDING);
            case CANCEL_REVIEW -> event.setState(EventState.CANCELED);
        }
    }

    private static UserShortDto toInitiatorDto(Initiator initiator) {
        return new UserShortDto(initiator.getInitiatorId(), initiator.getInitiatorName());
    }
}