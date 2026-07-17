package com.bbva.operationalevents.service.impl;

import com.bbva.operationalevents.dto.request.EventRequest;
import com.bbva.operationalevents.dto.response.AccountSummaryResponse;
import com.bbva.operationalevents.entity.OperationalEvent;
import com.bbva.operationalevents.enums.EventChannel;
import com.bbva.operationalevents.enums.EventType;
import com.bbva.operationalevents.exception.AccountNotFoundException;
import com.bbva.operationalevents.exception.DuplicateEventException;
import com.bbva.operationalevents.exception.EventNotFoundException;
import com.bbva.operationalevents.mapper.EventMapper;
import com.bbva.operationalevents.repository.OperationalEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceImplTest {

    @Mock
    private OperationalEventRepository repository;

    private EventServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new EventServiceImpl(repository, new EventMapper());
    }

    @Test
    void shouldCalculateAccountSummary() {
        List<OperationalEvent> events = List.of(
                event("EVT-001", EventType.CREDIT, "5000"),
                event("EVT-002", EventType.CREDIT, "1000"),
                event("EVT-003", EventType.DEBIT, "2500"),
                event("EVT-004", EventType.DEBIT, "500")
        );

        when(repository.findByAccountIdOrderByEventTimeAscEventIdAsc("ACC-001"))
                .thenReturn(events);

        AccountSummaryResponse response =
                service.getAccountSummary("ACC-001");

        assertEquals(new BigDecimal("6000"), response.totalCredits());
        assertEquals(new BigDecimal("3000"), response.totalDebits());
        assertEquals(new BigDecimal("3000"), response.balance());
        assertEquals(4, response.eventsCount());
    }

    @Test
    void shouldReturnNegativeBalanceWhenDebitsAreGreater() {
        List<OperationalEvent> events = List.of(
                event("EVT-001", EventType.CREDIT, "1000"),
                event("EVT-002", EventType.DEBIT, "2500")
        );

        when(repository.findByAccountIdOrderByEventTimeAscEventIdAsc("ACC-001"))
                .thenReturn(events);

        AccountSummaryResponse response =
                service.getAccountSummary("ACC-001");

        assertEquals(new BigDecimal("1000"), response.totalCredits());
        assertEquals(new BigDecimal("2500"), response.totalDebits());
        assertEquals(new BigDecimal("-1500"), response.balance());
        assertEquals(2, response.eventsCount());
    }

    @Test
    void shouldThrowNotFoundWhenAccountHasNoEvents() {
        when(repository.findByAccountIdOrderByEventTimeAscEventIdAsc("ACC-999"))
                .thenReturn(List.of());

        assertThrows(
                AccountNotFoundException.class,
                () -> service.getAccountSummary("ACC-999")
        );
    }

    @Test
    void shouldRejectDuplicateEventId() {
        EventRequest request = new EventRequest(
                "EVT-001",
                "ACC-001",
                EventType.DEBIT,
                new BigDecimal("1000"),
                EventChannel.WEB,
                Instant.parse("2026-07-13T10:00:00Z")
        );

        when(repository.existsById("EVT-001")).thenReturn(true);

        assertThrows(
                DuplicateEventException.class,
                () -> service.createEvent(request)
        );
    }

    @Test
    void shouldCreateValidEvent() {
        EventRequest request = new EventRequest(
                " EVT-001 ",
                " ACC-001 ",
                EventType.DEBIT,
                new BigDecimal("1000"),
                EventChannel.WEB,
                Instant.parse("2026-07-13T10:00:00Z")
        );

        when(repository.existsById("EVT-001")).thenReturn(false);
        when(repository.save(any(OperationalEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.createEvent(request);

        assertEquals("EVT-001", response.eventId());
        assertEquals("ACC-001", response.accountId());
    }


    @Test
    void shouldDeleteAllEvents() {
        service.deleteAllEvents();

        verify(repository).deleteAllInBatch();
    }

    @Test
    void shouldDeleteExistingEventById() {
        when(repository.existsById("EVT-001")).thenReturn(true);

        service.deleteEventById(" EVT-001 ");

        verify(repository).deleteById("EVT-001");
    }

    @Test
    void shouldThrowNotFoundWhenDeletingMissingEvent() {
        when(repository.existsById("EVT-999")).thenReturn(false);

        assertThrows(
                EventNotFoundException.class,
                () -> service.deleteEventById("EVT-999")
        );

        verify(repository, never()).deleteById("EVT-999");
    }

    private OperationalEvent event(
            String eventId,
            EventType type,
            String amount
    ) {
        return new OperationalEvent(
                eventId,
                "ACC-001",
                type,
                new BigDecimal(amount),
                EventChannel.WEB,
                Instant.parse("2026-07-13T10:00:00Z")
        );
    }
}
