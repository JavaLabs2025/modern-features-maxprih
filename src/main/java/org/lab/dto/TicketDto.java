package org.lab.dto;

import org.lab.model.TicketStatus;
import java.util.Set;
import java.util.UUID;

public record TicketDto(
    UUID id,
    String title,
    String description,
    TicketStatus status,
    UUID projectId,
    UUID milestoneId,
    Set<UserDto> assignees
) {}

