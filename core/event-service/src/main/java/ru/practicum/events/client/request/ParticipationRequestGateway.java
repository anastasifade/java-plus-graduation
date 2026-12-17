package ru.practicum.events.client.request;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.practicum.common.dto.request.ParticipationRequestCount;
import ru.practicum.common.dto.request.RequestStatus;
import ru.practicum.common.exception.ServiceUnavailableException;
import ru.practicum.events.dto.stats.ConfirmedRequestsMap;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ParticipationRequestGateway {

    private final ParticipationRequestClient client;

    public ConfirmedRequestsMap getConfirmedRequestCount(List<Long> eventIds) {
        try {
            Map<Long, Long> requestsMap = client.getRequestCount(eventIds, RequestStatus.CONFIRMED)
                    .stream()
                    .collect(Collectors.toMap(ParticipationRequestCount::eventId,
                            ParticipationRequestCount::confirmedRequests));
            return new ConfirmedRequestsMap(requestsMap);
        } catch (ServiceUnavailableException e) {
            log.warn("Request service unavailable: participation request count will not be shown in events.");
            return new ConfirmedRequestsMap(null);
        }
    }

    public boolean existsConfirmed(Long userId, Long eventId) {
        try {
            return client.existsConfirmed(userId, eventId);
        } catch (ServiceUnavailableException e) {
            log.warn("Request service unavailable: unable to proceed with request.");
            throw e;
        }
    }

}
