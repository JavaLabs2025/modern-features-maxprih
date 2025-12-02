package org.lab.exception;

public final class BugReportNotFoundException extends ResourceNotFoundException {
    public BugReportNotFoundException(String message) {
        super(message);
    }
}

