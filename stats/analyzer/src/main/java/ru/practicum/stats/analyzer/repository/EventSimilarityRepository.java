package ru.practicum.stats.analyzer.repository;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.stats.analyzer.model.EventSimilarity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EventSimilarityRepository extends JpaRepository<EventSimilarity, Long> {

    Optional<EventSimilarity> findByFirstEventAndSecondEvent(Long firstEvent, Long SecondEvent);

    @Query("""
            select e from EventSimilarity e
            where e.firstEvent = :event or e.secondEvent = :event
            """)
    List<EventSimilarity> findAllByEvent(@Param("event") Long event);

    @Query("""
            select e from EventSimilarity e
            where (e.firstEvent in :events and e.secondEvent not in :events)
            or (e.secondEvent in :events and e.firstEvent not in :events)
            order by e.score desc
            """)
    List<EventSimilarity> findMostSimilarTo(@Param("events") Collection<Long> events, Limit limit);

    @Query("""
            select e from EventSimilarity e
            where (e.firstEvent in :compared and e.secondEvent in :viewed)
            or (e.secondEvent in :compared and e.firstEvent in :viewed)
            order by e.score desc
            """)
    List<EventSimilarity> findMostSimilarViewed(@Param("compared") Collection<Long> comparedEvents,
                                                @Param("viewed") Collection<Long> viewedEvents);
}
