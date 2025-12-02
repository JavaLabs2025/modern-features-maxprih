package org.lab.dto;

import org.lab.model.MilestoneStatus;
import java.time.LocalDate;
import java.util.UUID;

public record MilestoneDto(
    UUID id,
    String name,
    LocalDate startDate,
    LocalDate endDate,
    MilestoneStatus status,
    UUID projectId
) {}

