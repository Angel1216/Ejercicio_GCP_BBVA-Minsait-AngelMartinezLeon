package com.bbva.operationalevents.service.impl;

import com.bbva.operationalevents.dto.request.EventRequest;
import com.bbva.operationalevents.dto.response.AccountSummaryResponse;
import com.bbva.operationalevents.dto.response.EventResponse;
import com.bbva.operationalevents.entity.OperationalEvent;
import com.bbva.operationalevents.enums.EventType;
import com.bbva.operationalevents.exception.AccountNotFoundException;
import com.bbva.operationalevents.exception.DuplicateEventException;
import com.bbva.operationalevents.exception.EventNotFoundException;
import com.bbva.operationalevents.mapper.EventMapper;
import com.bbva.operationalevents.repository.OperationalEventRepository;
import com.bbva.operationalevents.service.EventService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
public class EventServiceImpl implements EventService {

    private final OperationalEventRepository repository;
    private final EventMapper mapper;

    public EventServiceImpl(
            OperationalEventRepository repository,
            EventMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public EventResponse createEvent(EventRequest request) {
        String normalizedEventId = request.eventId().trim();

        if (repository.existsById(normalizedEventId)) {
            throw new DuplicateEventException(normalizedEventId);
        }

        try {
            OperationalEvent savedEvent = repository.save(mapper.toEntity(request));
            return mapper.toResponse(savedEvent);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateEventException(normalizedEventId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponse> findEvents(String accountId) {
        List<OperationalEvent> events = StringUtils.hasText(accountId)
                ? repository.findByAccountIdOrderByEventTimeAscEventIdAsc(
                        accountId.trim()
                )
                : repository.findAllByOrderByEventTimeAscEventIdAsc();

        return events.stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountSummaryResponse getAccountSummary(String accountId) {
        String normalizedAccountId = accountId.trim();
        List<OperationalEvent> events =
                repository.findByAccountIdOrderByEventTimeAscEventIdAsc(
                        normalizedAccountId
                );

        if (events.isEmpty()) {
            throw new AccountNotFoundException(normalizedAccountId);
        }

        BigDecimal totalCredits = sumAmountsByType(events, EventType.CREDIT);
        BigDecimal totalDebits = sumAmountsByType(events, EventType.DEBIT);
        BigDecimal balance = totalCredits.subtract(totalDebits);

        return new AccountSummaryResponse(
                normalizedAccountId,
                totalCredits,
                totalDebits,
                balance,
                events.size()
        );
    }

    @Override
    @Transactional
    public void deleteAllEvents() {
        repository.deleteAllInBatch();
    }

    @Override
    @Transactional
    public void deleteEventById(String eventId) {
        String normalizedEventId = eventId.trim();

        if (!repository.existsById(normalizedEventId)) {
            throw new EventNotFoundException(normalizedEventId);
        }

        repository.deleteById(normalizedEventId);
    }

    private BigDecimal sumAmountsByType(
            List<OperationalEvent> events,
            EventType type
    ) {
        return events.stream()
                .filter(event -> event.getType() == type)
                .map(OperationalEvent::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
