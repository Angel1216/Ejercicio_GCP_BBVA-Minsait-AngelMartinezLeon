package com.bbva.operationalevents.controller;

import com.bbva.operationalevents.dto.request.EventRequest;
import com.bbva.operationalevents.dto.response.EventResponse;
import com.bbva.operationalevents.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bbva.operationalevents.dto.response.ErrorResponse;
import com.bbva.operationalevents.dto.response.ValidationErrorResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.MediaType;

import java.util.List;

@RestController
@RequestMapping("/events")
@Validated
@Tag(name = "Events", description = "Registro, consulta y eliminación de eventos operativos")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @Operation(summary = "Registra un nuevo evento operativo")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Evento creado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = EventResponse.class
                            ),
                            examples = @ExampleObject(
                                    name = "Evento creado",
                                    value = """
                                        {
                                          "eventId": "EVT-001",
                                          "accountId": "ACC-001",
                                          "type": "DEBIT",
                                          "amount": 1000.00,
                                          "channel": "WEB",
                                          "eventTime": "2026-07-13T10:00:00Z"
                                        }
                                        """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Solicitud inválida",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ValidationErrorResponse.class
                            ),
                            examples = @ExampleObject(
                                    name = "Error de validación",
                                    value = """
                                        {
                                          "timestamp": "2026-07-15T20:00:00Z",
                                          "status": 400,
                                          "error": "Validation failed",
                                          "message": "The request contains invalid fields",
                                          "path": "/events",
                                          "fieldErrors": {
                                            "amount": "amount must be greater than zero"
                                          }
                                        }
                                        """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "eventId duplicado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            ),
                            examples = @ExampleObject(
                                    name = "Evento duplicado",
                                    value = """
                                        {
                                          "timestamp": "2026-07-15T20:00:00Z",
                                          "status": 409,
                                          "error": "Conflict",
                                          "message": "An event with eventId 'EVT-001' already exists",
                                          "path": "/events"
                                        }
                                        """
                            )
                    )
            )
    })
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody EventRequest request
    ) {
        EventResponse response = eventService.createEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Consulta eventos, opcionalmente filtrados por cuenta")
    @ApiResponse(
            responseCode = "200",
            description = "Consulta correcta",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(
                            implementation = EventResponse.class
                    ),
                    examples = @ExampleObject(
                            name = "Lista de eventos",
                            value = """
                                [
                                  {
                                    "eventId": "EVT-001",
                                    "accountId": "ACC-001",
                                    "type": "DEBIT",
                                    "amount": 1000.00,
                                    "channel": "WEB",
                                    "eventTime": "2026-07-13T10:00:00Z"
                                  }
                                ]
                                """
                    )
            )
    )
    public ResponseEntity<List<EventResponse>> findEvents(
            @RequestParam(required = false) String accountId
    ) {
        return ResponseEntity.ok(eventService.findEvents(accountId));
    }

    @DeleteMapping
    @Operation(summary = "Elimina todos los eventos registrados")
    @ApiResponse(responseCode = "204", description = "Todos los eventos fueron eliminados")
    public ResponseEntity<Void> deleteAllEvents() {
        eventService.deleteAllEvents();
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{eventId}")
    @Operation(summary = "Elimina un evento por su eventId")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Evento eliminado"),
            @ApiResponse(responseCode = "400", description = "eventId inválido"),
            @ApiResponse(responseCode = "404", description = "Evento no encontrado")
    })
    public ResponseEntity<Void> deleteEventById(
            @Parameter(description = "Identificador único del evento", example = "EVT-001")
            @PathVariable
            @NotBlank(message = "eventId is required")
            String eventId
    ) {
        eventService.deleteEventById(eventId);
        return ResponseEntity.noContent().build();
    }
}
