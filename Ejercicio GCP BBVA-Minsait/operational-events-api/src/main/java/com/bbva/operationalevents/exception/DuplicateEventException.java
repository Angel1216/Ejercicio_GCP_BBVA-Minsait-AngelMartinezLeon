package com.bbva.operationalevents.exception;

public class DuplicateEventException extends RuntimeException {

    public DuplicateEventException(String eventId) {
        super("An event with eventId '" + eventId + "' already exists");
    }
}
