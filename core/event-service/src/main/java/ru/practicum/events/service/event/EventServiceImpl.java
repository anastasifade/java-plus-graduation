package ru.practicum.events.service.event;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.common.dto.event.EventInternalDto;
import ru.practicum.common.dto.event.EventShortDto;
import ru.practicum.common.dto.event.EventState;
import ru.practicum.common.dto.event.SubscriptionEventSearchParams;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.common.exception.BadRequestException;
import ru.practicum.common.exception.ConflictException;
import ru.practicum.common.exception.NotFoundException;
import ru.practicum.events.dto.event.*;
import ru.practicum.events.enums.EventSort;
import ru.practicum.events.mapper.EventMapper;
import ru.practicum.events.model.Category;
import ru.practicum.events.model.Event;
import ru.practicum.events.model.QEvent;
import ru.practicum.events.repository.CategoryRepository;
import ru.practicum.events.repository.EventRepository;

import java.time.LocalDateTime;
import java.util.List;

import static ru.practicum.events.constants.DomainConstants.ADMIN_MIN_HOURS_BEFORE_START;
import static ru.practicum.events.constants.DomainConstants.OWNER_MIN_HOURS_BEFORE_START;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {

    private static final QEvent event = QEvent.event;

    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;
    private final BooleanExpressionBuilder builder;
    private final JPAQueryFactory queryFactory;

    @Override
    public List<EventShortDto> getAllByInitiator(Long initiatorId, Integer from, Integer size) {
        List<Event> events = eventRepository.findAllByInitiatorId(initiatorId, from, size);
        return asShortDto(events);
    }

    @Override
    public List<EventFullDto> searchPublic(EventSearchParams params) {
        BooleanBuilder expression = builder.build(params);
        List<Event> events = executeQuery(expression, params.sort(), params.from(), params.size());
        return asFullDto(events);
    }

    @Override
    public List<EventFullDto> searchAdmin(EventAdminSearchParams params) {
        BooleanBuilder expression = builder.build(params);
        List<Event> events = executeQuery(expression, params.from(), params.size());
        return asFullDto(events);
    }

    @Override
    public List<EventShortDto> searchBySubscription(SubscriptionEventSearchParams params) {
        BooleanBuilder expression = builder.build(params);
        List<Event> events = executeQuery(expression, params.from(), params.size());
        return asShortDto(events);
    }

    @Override
    public EventFullDto getByInitiator(Long initiatorId, Long eventId) {
        Event event = findByIdAndInitiator(eventId, initiatorId);
        return EventMapper.toFullDto(event);
    }

    @Override
    public List<EventShortDto> getAllByIds(List<Long> eventIds) {
        List<Event> events = eventRepository.findAllById(eventIds);
        return asShortDto(events);
    }

    @Override
    public EventFullDto getById(Long id) {
        Event event = eventRepository.findByIdAndState(id, EventState.PUBLISHED)
                .orElseThrow(() -> new NotFoundException(String.format("Event [id=%d] not found.", id)));

        return EventMapper.toFullDto(event);
    }

    @Override
    public EventInternalDto getInternalDetailsById(Long id) {
        Event event = findById(id);
        return EventMapper.toInternalDto(event);
    }

    @Override
    @Transactional
    public EventFullDto create(UserShortDto initiator, NewEventDto newEventDto) {
        Category category = getCategoryById(newEventDto.category());

        if (newEventDto.eventDate().isBefore(LocalDateTime.now().plusHours(OWNER_MIN_HOURS_BEFORE_START))) {
            throw new BadRequestException("Event must start at least 2 hours from now.");
        }

        Event event = EventMapper.toEntity(newEventDto, category, initiator);
        event = eventRepository.save(event);

        log.info("New event created: {}.", event);

        return EventMapper.toFullDto(event);
    }

    @Override
    @Transactional
    public EventFullDto updateByInitiator(Long initiatorId, Long eventId, UpdateEventUserRequest request) {
        Event event = findByIdAndInitiator(eventId, initiatorId);

        if (event.getState() != EventState.PENDING && event.getState() != EventState.CANCELED) {
            throw new ConflictException("Cannot modify event with status: " + event.getState());
        }

        if (request.eventDate() != null &&
                request.eventDate().isBefore(LocalDateTime.now().plusHours(OWNER_MIN_HOURS_BEFORE_START))) {
            throw new BadRequestException("Cannot modify event: start date must be at least 2 hours from now.");
        }

        Category category = getCategoryById(request.category());
        EventMapper.updateEntity(request, event, category);

        event = eventRepository.save(event);

        log.info("Event updated: {}.", event);
        return EventMapper.toFullDto(event);
    }

    @Override
    @Transactional
    public EventFullDto updateByAdmin(Long eventId, UpdateEventAdminRequest request) {
        if (request.eventDate() != null &&
                request.eventDate().isBefore(LocalDateTime.now().plusHours(ADMIN_MIN_HOURS_BEFORE_START))) {
            throw new BadRequestException("Cannot modify event: start date must be at least 1 hour from now.");
        }

        Category category = getCategoryById(request.category());
        Event event = findById(eventId);

        EventMapper.updateEntity(event, request, category);
        switch (request.stateAction()) {
            case null -> {
            }
            case PUBLISH_EVENT -> publish(event);
            case REJECT_EVENT -> reject(event);
        }

        event = eventRepository.save(event);
        log.info("Event updated by admin: {}.", event);
        return EventMapper.toFullDto(event);
    }

    private Event findByIdAndInitiator(Long eventId, Long initiatorId) {
        return eventRepository.findByIdAndInitiatorInitiatorId(eventId, initiatorId)
                .orElseThrow(() -> new NotFoundException(String.format("Event [id=%d] not found.", eventId)));
    }

    private Event findById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(String.format("Event [id=%d] not found.", id)));
    }

    private Category getCategoryById(Long id) {
        return id == null ? null :
                categoryRepository.findById(id)
                        .orElseThrow(() -> new NotFoundException(String.format("Category [id=%d] not found.", id)));
    }

    private void publish(Event event) {
        if (event.getState() != EventState.PENDING) {
            throw new ConflictException("Cannot publish event that is not in PENDING state");
        }

        event.setState(EventState.PUBLISHED);
        event.setPublishedOn(LocalDateTime.now());
    }

    private void reject(Event event) {
        if (event.getState() == EventState.PUBLISHED) {
            throw new ConflictException("Cannot reject already published event");
        }

        event.setState(EventState.CANCELED);
    }

    private List<Event> executeQuery(BooleanBuilder expression, int from, int size) {
        return executeQuery(expression, null, from, size);
    }

    private List<Event> executeQuery(BooleanBuilder expression, EventSort sort, int from, int size) {
        JPAQuery<Event> query = queryFactory
                .selectFrom(event)
                .join(event.category).fetchJoin()
                .where(expression);

        if (EventSort.EVENT_DATE.equals(sort)) {
            query.orderBy(event.eventDate.asc(), event.id.asc());
        } else {
            query.orderBy(event.id.asc());
        }

        return query.offset(from)
                .limit(size)
                .fetch();
    }

    private List<EventShortDto> asShortDto(List<Event> events) {
        return events.stream()
                .map(EventMapper::toShortDto)
                .toList();
    }

    private List<EventFullDto> asFullDto(List<Event> events) {
        return events.stream()
                .map(EventMapper::toFullDto)
                .toList();
    }

}
