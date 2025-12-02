package org.lab.dto;

import java.util.UUID;

public record CreateBugReportDto(
        String title,
        String description,
        UUID projectId
) {
}
