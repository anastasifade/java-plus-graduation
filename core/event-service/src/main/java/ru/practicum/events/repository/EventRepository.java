package ru.practicum.events.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import ru.practicum.common.dto.event.EventState;
import ru.practicum.events.model.Event;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long>, QuerydslPredicateExecutor<Event> {

    boolean existsByCategoryId(Long categoryId);

    Optional<Event> findByIdAndState(Long id, EventState state);

    Optional<Event> findByIdAndInitiatorInitiatorId(Long eventId, Long userId);

    @Query(value = """
            SELECT *
            FROM events
            WHERE initiator_id = :initiator_id
            ORDER BY id ASC
            LIMIT :limit
            OFFSET :offset
            """, nativeQuery = true)
    List<Event> findAllByInitiatorId(@Param("initiator_id") Long initiatorId,
                                     @Param("offset") int offset,
                                     @Param("limit") int limit);
}