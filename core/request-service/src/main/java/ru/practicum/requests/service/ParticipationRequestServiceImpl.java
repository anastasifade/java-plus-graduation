package ru.practicum.requests.service;

import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.common.dto.event.EventInternalDto;
import ru.practicum.common.dto.event.EventState;
import ru.practicum.common.dto.request.ParticipationRequestCount;
import ru.practicum.common.dto.request.RequestStatus;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.common.exception.ConflictException;
import ru.practicum.common.exception.NotFoundException;
import ru.practicum.requests.dto.ParticipationRequestDto;
import ru.practicum.requests.dto.ParticipationStatusUpdateRequest;
import ru.practicum.requests.dto.ParticipationStatusUpdateResult;
import ru.practicum.requests.mapper.ParticipationRequestMapper;
import ru.practicum.requests.model.ParticipationRequest;
import ru.practicum.requests.repository.ParticipationRequestRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ParticipationRequestServiceImpl implements ParticipationRequestService {

    private final ParticipationRequestRepository repository;

    @Override
    public List<ParticipationRequestDto> getByRequester(Long userId) {
        List<ParticipationRequest> requests = repository.findAllByRequesterId(userId);
        return requests.stream()
                .map(ParticipationRequestMapper::toDto)
                .toList();
    }

    @Override
    public List<ParticipationRequestDto> getByEvent(Long eventId) {
        List<ParticipationRequest> requests = repository.findAllByEventId(eventId);
        return requests.stream()
                .map(ParticipationRequestMapper::toDto)
                .toList();
    }

    @Override
    public boolean existsConfirmed(Long requesterId, Long eventId) {
        return repository.existsByRequesterIdAndEventIdAndStatus(requesterId, eventId, RequestStatus.CONFIRMED);
    }

    @Override
    public List<ParticipationRequestCount> countAllByEventAndStatus(List<Long> eventIds, RequestStatus status) {
        return repository.countAllByEventIdAndStatus(eventIds, status);
    }

    @Override
    @Transactional
    public ParticipationRequestDto create(UserShortDto requester, EventInternalDto event) {
        if (repository.existsByRequesterIdAndEventId(requester.id(), event.id())) {
            throw new ConflictException("Request already exists.");
        }

        if (requester.id().equals(event.initiatorId())) {
            throw new ConflictException("Cannot request participation in an event as the initiator.");
        }

        if (!EventState.PUBLISHED.equals(event.state())) {
            throw new ConflictException("Cannot request participation in an unpublished event.");
        }

        if (isLimitReached(event)) {
            throw new ConflictException("Participation limit reached. Cannot request participation.");
        }

        ParticipationRequest request = ParticipationRequestMapper.toRequest(requester, event);
        repository.save(request);

        log.info("Participation request created: {}.", request);
        return ParticipationRequestMapper.toDto(request);
    }

    @Override
    @Transactional
    public ParticipationStatusUpdateResult updateStatus(UserShortDto requester,
                                                        EventInternalDto event,
                                                        ParticipationStatusUpdateRequest dto) {
        if (event.initiatorId() != requester.id()) {
            throw new ValidationException("Not authorized to update participation request status.");
        }

        if (RequestStatus.CONFIRMED.equals(dto.status()) && isLimitReached(event)) {
            throw new ConflictException("Participation limit reached.");
        }

        List<ParticipationRequest> requests = findAllById(dto.requestIds());
        if (requests.stream()
                .anyMatch(request -> !RequestStatus.PENDING.equals(request.getStatus()))) {
            throw new ConflictException("Cannot modify requests with status that is not PENDING.");
        }

        requests = setStatus(requests, dto.status(), event);
        repository.saveAll(requests);

        List<ParticipationRequestDto> confirmed = getDtoByStatus(requests, RequestStatus.CONFIRMED);
        List<ParticipationRequestDto> rejected = getDtoByStatus(requests, RequestStatus.REJECTED);
        log.debug("Requests updated. Confirmed: {}. Rejected: {}.", confirmed, rejected);

        return new ParticipationStatusUpdateResult(confirmed, rejected);
    }

    @Override
    @Transactional
    public ParticipationRequestDto cancel(Long userId, Long requestId) {
        ParticipationRequest request = repository.findByIdAndRequesterId(requestId, userId)
                .orElseThrow(() -> new NotFoundException(String.format("Request [id=%d] not found.", requestId)));

        request.setStatus(RequestStatus.CANCELED);
        repository.save(request);

        log.info("Participation request canceled: {}.", request);
        return ParticipationRequestMapper.toDto(request);
    }

    private boolean isLimitReached(EventInternalDto event) {
        long confirmedCount = repository.countByEventIdAndStatus(event.id(), RequestStatus.CONFIRMED);
        int limit = event.participantLimit();
        return limit != 0 && confirmedCount >= limit;
    }

    private List<ParticipationRequest> findAllById(Set<Long> requestIds) {
        List<ParticipationRequest> requests = repository.findAllById(requestIds);

        if (requests.size() != requestIds.size()) {
            Set<Long> foundIds = requests.stream()
                    .map(ParticipationRequest::getId)
                    .collect(Collectors.toSet());

            List<Long> missingIds = requestIds
                    .stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();

            throw new NotFoundException(String.format("Participation requests with ids: [%s] not found.", missingIds));
        }

        return requests;
    }

    private List<ParticipationRequest> setStatus(List<ParticipationRequest> requests, RequestStatus status,
                                                 EventInternalDto event) {
        int limit = event.participantLimit();
        long confirmedCount = repository.countByEventIdAndStatus(event.id(), RequestStatus.CONFIRMED);

        if (status == RequestStatus.REJECTED || (limit != 0 && confirmedCount >= limit)) {
            requests.forEach(request -> request.setStatus(RequestStatus.REJECTED));
            log.info("Requests for event [id={}] updated. Status set to: {}.", event.id(), RequestStatus.REJECTED);
            return requests;
        }

        if (limit == 0 && status == RequestStatus.CONFIRMED) {
            requests.forEach(request -> request.setStatus(RequestStatus.CONFIRMED));
            log.info("Requests for event [id={}] updated. Status set to: {}.", event.id(), RequestStatus.CONFIRMED);
            return requests;
        }

        for (ParticipationRequest request : requests) {
            if (confirmedCount < limit) {
                request.setStatus(RequestStatus.CONFIRMED);
                confirmedCount++;
            } else {
                request.setStatus(RequestStatus.REJECTED);
            }
        }

        log.info("Requests for event [id={}] updated.", event.id());
        return requests;
    }

    private List<ParticipationRequestDto> getDtoByStatus(List<ParticipationRequest> requests,
                                                         RequestStatus status) {
        return requests.stream()
                .filter(request -> request.getStatus() == status)
                .map(ParticipationRequestMapper::toDto)
                .toList();
    }


}
