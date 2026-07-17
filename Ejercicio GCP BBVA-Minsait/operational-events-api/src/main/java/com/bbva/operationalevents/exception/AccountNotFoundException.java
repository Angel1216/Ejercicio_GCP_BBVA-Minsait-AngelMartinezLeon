package com.bbva.operationalevents.exception;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(String accountId) {
        super("No events were found for accountId '" + accountId + "'");
    }
}
