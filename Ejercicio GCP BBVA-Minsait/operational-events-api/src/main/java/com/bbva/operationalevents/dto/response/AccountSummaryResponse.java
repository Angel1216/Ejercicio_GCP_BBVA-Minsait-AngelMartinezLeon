package com.bbva.operationalevents.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(
        name = "AccountSummaryResponse",
        description = "Resumen financiero de los eventos de una cuenta"
)
public record AccountSummaryResponse(

        @Schema(
                description = "Identificador de la cuenta",
                example = "ACC-001"
        )
        String accountId,

        @Schema(
                description = "Suma de todos los eventos tipo CREDIT",
                example = "5000.00"
        )
        BigDecimal totalCredits,

        @Schema(
                description = "Suma de todos los eventos tipo DEBIT",
                example = "2500.00"
        )
        BigDecimal totalDebits,

        @Schema(
                description = "Resultado de totalCredits menos totalDebits",
                example = "2500.00"
        )
        BigDecimal balance,

        @Schema(
                description = "Cantidad total de eventos de la cuenta",
                example = "4"
        )
        long eventsCount
) {
}
