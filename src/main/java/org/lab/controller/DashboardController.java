package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping("/projects/{projectId}")
    public DashboardService.ProjectDashboard getProjectDashboard(@PathVariable UUID projectId) {
        return dashboardService.getProjectDashboard(projectId);
    }
}
