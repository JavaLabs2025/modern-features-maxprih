package org.lab.exception;

public sealed class ResourceNotFoundException extends RuntimeException 
    permits ProjectNotFoundException, UserNotFoundException, MilestoneNotFoundException, TicketNotFoundException, BugReportNotFoundException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
