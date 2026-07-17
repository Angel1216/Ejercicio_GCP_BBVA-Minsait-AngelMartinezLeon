package com.bbva.operationalevents.dto.request;

import com.bbva.operationalevents.enums.EventChannel;
import com.bbva.operationalevents.enums.EventType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(
        name = "EventRequest",
        description = "Datos necesarios para registrar un evento operativo"
)
public record EventRequest(
        @Schema(
                description = "Identificador único del evento",
                example = "EVT-001"
        )
        @NotBlank(message = "eventId is required")
        String eventId,

        @Schema(
                description = "Identificador de la cuenta",
                example = "ACC-001"
        )
        @NotBlank(message = "accountId is required")
        String accountId,

        @Schema(
                description = "Tipo de movimiento",
                example = "DEBIT",
                allowableValues = {"DEBIT", "CREDIT"}
        )
        @NotNull(message = "type is required")
        EventType type,

        @Schema(
                description = "Monto del evento",
                example = "1000.00"
        )
        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "amount must be greater than zero")
        @Digits(integer = 17, fraction = 2,
                message = "amount must contain at most 17 integer digits and 2 decimals")
        BigDecimal amount,

        @Schema(
                description = "Canal desde el cual se generó el evento",
                example = "WEB",
                allowableValues = {"WEB", "APP", "BRANCH"}
        )
        @NotNull(message = "channel is required")
        EventChannel channel,

        @Schema(
                description = "Fecha y hora del evento en formato UTC ISO-8601",
                example = "2026-07-13T10:00:00Z"
        )
        @NotNull(message = "eventTime is required")
        Instant eventTime
) {
}
