package org.lab.exception;

public final class MilestoneNotFoundException extends ResourceNotFoundException {
    public MilestoneNotFoundException(String message) {
        super(message);
    }
}

