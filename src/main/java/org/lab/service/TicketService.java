package org.lab.service;

import lombok.RequiredArgsConstructor;
import org.lab.dto.CreateTicketDto;
import org.lab.dto.TicketDto;
import org.lab.exception.ResourceNotFoundException;
import org.lab.mapper.TicketMapper;
import org.lab.model.Milestone;
import org.lab.model.Project;
import org.lab.model.Role;
import org.lab.model.Ticket;
import org.lab.model.TicketStatus;
import org.lab.model.User;
import org.lab.repository.MilestoneRepository;
import org.lab.repository.ProjectRepository;
import org.lab.repository.TicketRepository;
import org.lab.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final ProjectRepository projectRepository;
    private final MilestoneRepository milestoneRepository;
    private final UserRepository userRepository;
    private final TicketMapper mapper;

    @Transactional
    public TicketDto createTicket(CreateTicketDto dto) {
        Project project = projectRepository.findById(dto.projectId())
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Project with id %s not found", dto.projectId())));
        
        Milestone milestone = milestoneRepository.findById(dto.milestoneId())
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Milestone with id %s not found", dto.milestoneId())));

        Ticket ticket = Ticket.builder()
            .title(dto.title())
            .description(dto.description())
            .status(TicketStatus.NEW)
            .project(project)
            .milestone(milestone)
            .build();

        return mapper.toDto(ticketRepository.save(ticket));
    }

    @Transactional
    public void assignDeveloper(UUID ticketId, UUID developerId) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Ticket with id %s not found", ticketId)));
        User developer = userRepository.findById(developerId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("User with id %s not found", developerId)));

        if (developer.getRole() != Role.DEVELOPER) {
            throw new IllegalArgumentException(String.format("User %s is not a Developer", developer.getUsername()));
        }

        ticket.getAssignees().add(developer);
        ticket.setStatus(TicketStatus.ACCEPTED);
        ticketRepository.save(ticket);
    }

    @Transactional
    public TicketDto updateStatus(UUID ticketId, TicketStatus newStatus) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Ticket with id %s not found", ticketId)));
        
        TicketStatus currentStatus = ticket.getStatus();
        validateStatusTransition(currentStatus, newStatus);
        
        ticket.setStatus(newStatus);
        return mapper.toDto(ticketRepository.save(ticket));
    }

    private void validateStatusTransition(TicketStatus currentStatus, TicketStatus newStatus) {
        if (currentStatus == newStatus) {
            return;
        }
        
        boolean isValidTransition = switch (currentStatus) {
            case NEW -> newStatus == TicketStatus.ACCEPTED;
            case ACCEPTED -> newStatus == TicketStatus.IN_PROGRESS || newStatus == TicketStatus.COMPLETED;
            case IN_PROGRESS -> newStatus == TicketStatus.COMPLETED || newStatus == TicketStatus.ACCEPTED;
            case COMPLETED -> false;
        };

        if (!isValidTransition) {
            throw new IllegalArgumentException(
                String.format("Invalid status transition from %s to %s", currentStatus, newStatus)
            );
        }
    }
}
