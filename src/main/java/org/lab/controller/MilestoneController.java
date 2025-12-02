package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.CreateMilestoneDto;
import org.lab.dto.MilestoneDto;
import org.lab.model.MilestoneStatus;
import org.lab.service.MilestoneService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/milestones")
@RequiredArgsConstructor
public class MilestoneController {
    private final MilestoneService milestoneService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MANAGER')")
    public MilestoneDto createMilestone(@RequestBody CreateMilestoneDto dto) {
        return milestoneService.createMilestone(dto);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public MilestoneDto updateStatus(@PathVariable UUID id, @RequestParam MilestoneStatus status) {
        return milestoneService.updateStatus(id, status);
    }
}
