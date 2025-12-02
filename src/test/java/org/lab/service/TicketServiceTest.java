package org.lab.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lab.dto.CreateTicketDto;
import org.lab.dto.TicketDto;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private MilestoneRepository milestoneRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TicketMapper mapper;

    @InjectMocks
    private TicketService ticketService;

    @Test
    void createTicket_shouldCreateTicket_whenProjectAndMilestoneExist() {
        UUID projectId = UUID.randomUUID();
        UUID milestoneId = UUID.randomUUID();
        CreateTicketDto dto = new CreateTicketDto("Ticket 1", "Desc", projectId, milestoneId);
        Project project = Project.builder().id(projectId).build();
        Milestone milestone = Milestone.builder().id(milestoneId).build();
        Ticket ticket = Ticket.builder().id(UUID.randomUUID()).title("Ticket 1").build();
        TicketDto expectedDto = new TicketDto(ticket.getId(), "Ticket 1", "Desc", TicketStatus.NEW, projectId, milestoneId, null);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(milestoneRepository.findById(milestoneId)).thenReturn(Optional.of(milestone));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);
        when(mapper.toDto(ticket)).thenReturn(expectedDto);

        TicketDto result = ticketService.createTicket(dto);

        assertThat(result).isEqualTo(expectedDto);
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    void assignDeveloper_shouldAssign_whenUserIsDeveloper() {
        UUID ticketId = UUID.randomUUID();
        UUID devId = UUID.randomUUID();
        Ticket ticket = Ticket.builder().id(ticketId).assignees(new HashSet<>()).status(TicketStatus.NEW).build();
        User developer = User.builder().id(devId).username("dev").role(Role.DEVELOPER).build();

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(userRepository.findById(devId)).thenReturn(Optional.of(developer));

        ticketService.assignDeveloper(ticketId, devId);

        assertThat(ticket.getAssignees()).contains(developer);
        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.ACCEPTED);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void assignDeveloper_shouldThrowException_whenUserIsNotDeveloper() {
        UUID ticketId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Ticket ticket = Ticket.builder().id(ticketId).build();
        User user = User.builder().id(userId).username("user").role(Role.TESTER).build();

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> ticketService.assignDeveloper(ticketId, userId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("User user is not a Developer");
    }

    @Test
    void createTicket_shouldThrowException_whenProjectNotFound() {
        UUID projectId = UUID.randomUUID();
        UUID milestoneId = UUID.randomUUID();
        CreateTicketDto dto = new CreateTicketDto("Ticket 1", "Desc", projectId, milestoneId);

        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.createTicket(dto))
            .isInstanceOf(org.lab.exception.ResourceNotFoundException.class)
            .hasMessageContaining("Project with id " + projectId + " not found");
    }

    @Test
    void createTicket_shouldThrowException_whenMilestoneNotFound() {
        UUID projectId = UUID.randomUUID();
        UUID milestoneId = UUID.randomUUID();
        CreateTicketDto dto = new CreateTicketDto("Ticket 1", "Desc", projectId, milestoneId);
        Project project = Project.builder().id(projectId).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(milestoneRepository.findById(milestoneId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.createTicket(dto))
            .isInstanceOf(org.lab.exception.ResourceNotFoundException.class)
            .hasMessageContaining("Milestone with id " + milestoneId + " not found");
    }

    @Test
    void assignDeveloper_shouldThrowException_whenTicketNotFound() {
        UUID ticketId = UUID.randomUUID();
        UUID devId = UUID.randomUUID();

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.assignDeveloper(ticketId, devId))
            .isInstanceOf(org.lab.exception.ResourceNotFoundException.class)
            .hasMessageContaining("Ticket with id " + ticketId + " not found");
    }

    @Test
    void assignDeveloper_shouldThrowException_whenUserNotFound() {
        UUID ticketId = UUID.randomUUID();
        UUID devId = UUID.randomUUID();
        Ticket ticket = Ticket.builder().id(ticketId).assignees(new HashSet<>()).build();

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(userRepository.findById(devId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.assignDeveloper(ticketId, devId))
            .isInstanceOf(org.lab.exception.ResourceNotFoundException.class)
            .hasMessageContaining("User with id " + devId + " not found");
    }

    @Test
    void updateStatus_shouldUpdateStatus_whenTicketExists() {
        UUID ticketId = UUID.randomUUID();
        Ticket ticket = Ticket.builder().id(ticketId).status(TicketStatus.ACCEPTED).build();
        TicketDto expectedDto = new TicketDto(ticketId, "Ticket 1", "Desc", TicketStatus.COMPLETED, null, null, null);

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(ticket)).thenReturn(ticket);
        when(mapper.toDto(ticket)).thenReturn(expectedDto);

        TicketDto result = ticketService.updateStatus(ticketId, TicketStatus.COMPLETED);

        assertThat(result.status()).isEqualTo(TicketStatus.COMPLETED);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void updateStatus_shouldThrowException_whenTicketNotFound() {
        UUID ticketId = UUID.randomUUID();

        when(ticketRepository.findById(ticketId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.updateStatus(ticketId, TicketStatus.COMPLETED))
            .isInstanceOf(org.lab.exception.ResourceNotFoundException.class)
            .hasMessageContaining("Ticket with id " + ticketId + " not found");
    }
}
