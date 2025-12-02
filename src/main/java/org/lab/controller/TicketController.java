package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.CreateTicketDto;
import org.lab.dto.TicketDto;
import org.lab.model.TicketStatus;
import org.lab.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService ticketService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MANAGER', 'TEAMLEAD')")
    public TicketDto createTicket(@RequestBody CreateTicketDto dto) {
        return ticketService.createTicket(dto);
    }

    @PutMapping("/{id}/assignees/{userId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'TEAMLEAD')")
    public void assignDeveloper(@PathVariable UUID id, @PathVariable UUID userId) {
        ticketService.assignDeveloper(id, userId);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('MANAGER', 'TEAMLEAD', 'DEVELOPER')")
    public TicketDto updateStatus(@PathVariable UUID id, @RequestParam TicketStatus status) {
        return ticketService.updateStatus(id, status);
    }
}
