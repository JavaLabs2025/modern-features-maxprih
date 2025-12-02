package org.lab.dto;

import java.util.UUID;

public record CreateProjectDto(
        String name,
        String description,
        UUID managerId
) {}
