package com.bbva.operationalevents.dto.response;

import com.bbva.operationalevents.enums.EventChannel;
import com.bbva.operationalevents.enums.EventType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(
        name = "EventResponse",
        description = "Evento operativo registrado"
)
public record EventResponse(

        @Schema(example = "EVT-001")
        String eventId,

        @Schema(example = "ACC-001")
        String accountId,

        @Schema(
                example = "DEBIT",
                allowableValues = {"DEBIT", "CREDIT"}
        )
        EventType type,

        @Schema(example = "1000.00")
        BigDecimal amount,

        @Schema(
                example = "WEB",
                allowableValues = {"WEB", "APP", "BRANCH"}
        )
        EventChannel channel,

        @Schema(example = "2026-07-13T10:00:00Z")
        Instant eventTime
) {
}
