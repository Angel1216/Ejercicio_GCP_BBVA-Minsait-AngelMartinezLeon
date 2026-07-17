package com.bbva.operationalevents.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "HealthResponse",
        description = "Estado actual de la API"
)
public record HealthResponse(

        @Schema(
                description = "Estado de disponibilidad",
                example = "UP"
        )
        String status
    ) {
}
