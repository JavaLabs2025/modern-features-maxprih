package org.lab.exception;

public sealed class BusinessValidationException extends RuntimeException 
    permits MilestoneValidationException, ProjectValidationException {
    public BusinessValidationException(String message) {
        super(message);
    }
}
