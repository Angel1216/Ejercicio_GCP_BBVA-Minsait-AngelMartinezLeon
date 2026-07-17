package com.bbva.operationalevents.controller;

import com.bbva.operationalevents.dto.response.HealthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Health", description = "Estado básico de la API")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Valida que la API esté disponible")
    @ApiResponse(
            responseCode = "200",
            description = "La API se encuentra disponible",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(
                            implementation = HealthResponse.class
                    ),
                    examples = @ExampleObject(
                            value = """
                                    {
                                      "status": "UP"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(new HealthResponse("UP"));
    }
}
