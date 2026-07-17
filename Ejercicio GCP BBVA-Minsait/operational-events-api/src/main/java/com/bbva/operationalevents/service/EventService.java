package com.bbva.operationalevents.service;

import com.bbva.operationalevents.dto.request.EventRequest;
import com.bbva.operationalevents.dto.response.AccountSummaryResponse;
import com.bbva.operationalevents.dto.response.EventResponse;

import java.util.List;

public interface EventService {

    EventResponse createEvent(EventRequest request);

    List<EventResponse> findEvents(String accountId);

    AccountSummaryResponse getAccountSummary(String accountId);

    void deleteAllEvents();

    void deleteEventById(String eventId);
}
