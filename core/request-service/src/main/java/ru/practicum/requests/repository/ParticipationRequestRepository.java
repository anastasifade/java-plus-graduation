package ru.practicum.requests.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.common.dto.request.ParticipationRequestCount;
import ru.practicum.common.dto.request.RequestStatus;
import ru.practicum.requests.model.ParticipationRequest;

import java.util.List;
import java.util.Optional;

public interface ParticipationRequestRepository extends JpaRepository<ParticipationRequest, Long> {

    List<ParticipationRequest> findAllByRequesterId(Long userId);

    boolean existsByRequesterIdAndEventId(Long requesterId, Long eventId);

    boolean existsByRequesterIdAndEventIdAndStatus(Long requesterId, Long eventId, RequestStatus status);

    long countByEventIdAndStatus(Long eventId, RequestStatus status);

    @Query("""
            select new ru.practicum.common.dto.request.ParticipationRequestCount(r.eventId, count(r))
            from ParticipationRequest r
            where r.eventId in :eventIds and r.status = :status
            group by r.eventId
            """)
    List<ParticipationRequestCount> countAllByEventIdAndStatus(@Param("eventIds") List<Long> eventIds,
                                                               @Param("status") RequestStatus status);

    Optional<ParticipationRequest> findByIdAndRequesterId(Long requestId, Long userId);

    List<ParticipationRequest> findAllByEventId(Long eventId);
}