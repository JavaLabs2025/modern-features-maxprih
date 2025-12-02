package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.BugReportDto;
import org.lab.dto.CreateBugReportDto;
import org.lab.model.BugReportStatus;
import org.lab.service.BugReportService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/bug-reports")
@RequiredArgsConstructor
public class BugReportController {
    private final BugReportService bugReportService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('DEVELOPER', 'TESTER')")
    public BugReportDto createBugReport(@RequestBody CreateBugReportDto dto, @AuthenticationPrincipal Jwt jwt) {
        UUID reporterId = UUID.fromString(jwt.getSubject());
        return bugReportService.createBugReport(dto, reporterId);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'TESTER')")
    public BugReportDto updateStatus(@PathVariable UUID id, @RequestParam BugReportStatus status) {
        return bugReportService.updateStatus(id, status);
    }
}
