package com.bbva.operationalevents.mapper;

import com.bbva.operationalevents.dto.request.EventRequest;
import com.bbva.operationalevents.dto.response.EventResponse;
import com.bbva.operationalevents.entity.OperationalEvent;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public OperationalEvent toEntity(EventRequest request) {
        return new OperationalEvent(
                request.eventId().trim(),
                request.accountId().trim(),
                request.type(),
                request.amount(),
                request.channel(),
                request.eventTime()
        );
    }

    public EventResponse toResponse(OperationalEvent event) {
        return new EventResponse(
                event.getEventId(),
                event.getAccountId(),
                event.getType(),
                event.getAmount(),
                event.getChannel(),
                event.getEventTime()
        );
    }
}
