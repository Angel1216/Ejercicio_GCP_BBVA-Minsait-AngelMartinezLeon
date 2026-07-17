package com.bbva.operationalevents.exception;

public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(String eventId) {
        super("No event was found with eventId '" + eventId + "'");
    }
}
