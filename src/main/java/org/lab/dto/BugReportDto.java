package org.lab.dto;

import org.lab.model.BugReportStatus;
import java.util.UUID;

public record BugReportDto(
    UUID id,
    String title,
    String description,
    BugReportStatus status,
    UUID projectId,
    UserDto reporter
) {}

