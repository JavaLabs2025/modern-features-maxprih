package org.lab.dto;

import java.util.UUID;

public record CreateTicketDto(
        String title,
        String description,
        UUID projectId,
        UUID milestoneId
) {}
