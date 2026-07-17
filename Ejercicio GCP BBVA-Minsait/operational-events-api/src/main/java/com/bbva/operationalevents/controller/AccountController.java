package com.bbva.operationalevents.controller;

import com.bbva.operationalevents.dto.response.AccountSummaryResponse;
import com.bbva.operationalevents.dto.response.ErrorResponse;
import com.bbva.operationalevents.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/accounts")
@Validated
@Tag(name = "Accounts", description = "Resumen de eventos por cuenta")
public class AccountController {

    private final EventService eventService;

    public AccountController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/{accountId}/summary")
    @Operation(summary = "Obtiene el resumen financiero de una cuenta")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Resumen obtenido correctamente",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = AccountSummaryResponse.class
                            ),
                            examples = @ExampleObject(
                                    name = "Resumen de cuenta",
                                    value = """
                                            {
                                              "accountId": "ACC-001",
                                              "totalCredits": 5000.00,
                                              "totalDebits": 2500.00,
                                              "balance": 2500.00,
                                              "eventsCount": 4
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "accountId inválido",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existen eventos para la cuenta",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            ),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "timestamp": "2026-07-15T20:00:00Z",
                                              "status": 404,
                                              "error": "Not Found",
                                              "message": "No events were found for accountId 'ACC-999'",
                                              "path": "/accounts/ACC-999/summary"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<AccountSummaryResponse> getAccountSummary(
            @PathVariable
            @NotBlank(message = "accountId is required")
            String accountId
    ) {
        return ResponseEntity.ok(eventService.getAccountSummary(accountId));
    }
}
