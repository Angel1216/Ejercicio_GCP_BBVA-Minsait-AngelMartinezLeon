package com.bbva.operationalevents.entity;

import com.bbva.operationalevents.enums.EventChannel;
import com.bbva.operationalevents.enums.EventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "operational_events")
public class OperationalEvent {

    @Id
    @Column(name = "event_id", nullable = false, updatable = false, length = 100)
    private String eventId;

    @Column(name = "account_id", nullable = false, length = 100)
    private String accountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 20)
    private EventType type;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 20)
    private EventChannel channel;

    @Column(name = "event_time", nullable = false)
    private Instant eventTime;

    protected OperationalEvent() {
    }

    public OperationalEvent(
            String eventId,
            String accountId,
            EventType type,
            BigDecimal amount,
            EventChannel channel,
            Instant eventTime
    ) {
        this.eventId = eventId;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.channel = channel;
        this.eventTime = eventTime;
    }

    public String getEventId() {
        return eventId;
    }

    public String getAccountId() {
        return accountId;
    }

    public EventType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public EventChannel getChannel() {
        return channel;
    }

    public Instant getEventTime() {
        return eventTime;
    }
}
