package org.lab.dto;

import java.time.LocalDate;
import java.util.UUID;

public record CreateMilestoneDto(
        String name,
        LocalDate startDate,
        LocalDate endDate,
        UUID projectId
) {}
