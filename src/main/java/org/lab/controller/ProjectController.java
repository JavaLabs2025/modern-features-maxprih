package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.CreateProjectDto;
import org.lab.dto.ProjectDto;
import org.lab.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MANAGER')")
    public ProjectDto createProject(@RequestBody CreateProjectDto dto) {
        return projectService.createProject(dto);
    }

    @GetMapping
    public List<ProjectDto> getAllProjects() {
        return projectService.getAllProjects();
    }

    @GetMapping("/{id}")
    public ProjectDto getProject(@PathVariable UUID id) {
        return projectService.getProject(id);
    }

    @PutMapping("/{id}/team-lead/{userId}")
    @PreAuthorize("hasRole('MANAGER')")
    public void setTeamLead(@PathVariable UUID id, @PathVariable UUID userId) {
        projectService.setTeamLead(id, userId);
    }

    @PutMapping("/{id}/developers/{userId}")
    @PreAuthorize("hasRole('MANAGER')")
    public void addDeveloper(@PathVariable UUID id, @PathVariable UUID userId) {
        projectService.addDeveloper(id, userId);
    }

    @PutMapping("/{id}/testers/{userId}")
    @PreAuthorize("hasRole('MANAGER')")
    public void addTester(@PathVariable UUID id, @PathVariable UUID userId) {
        projectService.addTester(id, userId);
    }
}
