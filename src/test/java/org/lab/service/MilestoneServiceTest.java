package org.lab.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lab.dto.CreateMilestoneDto;
import org.lab.dto.MilestoneDto;
import org.lab.exception.BusinessValidationException;
import org.lab.mapper.MilestoneMapper;
import org.lab.model.Milestone;
import org.lab.model.MilestoneStatus;
import org.lab.model.Project;
import org.lab.model.Ticket;
import org.lab.model.TicketStatus;
import org.lab.repository.MilestoneRepository;
import org.lab.repository.ProjectRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MilestoneServiceTest {

    @Mock
    private MilestoneRepository milestoneRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private MilestoneMapper mapper;

    @InjectMocks
    private MilestoneService milestoneService;

    @Test
    void createMilestone_shouldCreate_whenNoActiveMilestoneExists() {
        UUID projectId = UUID.randomUUID();
        CreateMilestoneDto dto = new CreateMilestoneDto("M1", LocalDate.now(), LocalDate.now().plusDays(7), projectId);
        Project project = Project.builder().id(projectId).name("Project A").milestones(Collections.emptySet()).build();
        Milestone milestone = Milestone.builder().id(UUID.randomUUID()).name("M1").status(MilestoneStatus.OPEN).build();
        MilestoneDto expectedDto = new MilestoneDto(milestone.getId(), "M1", null, null, MilestoneStatus.OPEN, projectId);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(milestoneRepository.save(any(Milestone.class))).thenReturn(milestone);
        when(mapper.toDto(milestone)).thenReturn(expectedDto);

        MilestoneDto result = milestoneService.createMilestone(dto);

        assertThat(result).isEqualTo(expectedDto);
        verify(milestoneRepository).save(any(Milestone.class));
    }

    @Test
    void createMilestone_shouldThrowException_whenProjectNotFound() {
        UUID projectId = UUID.randomUUID();
        CreateMilestoneDto dto = new CreateMilestoneDto("M1", LocalDate.now(), LocalDate.now().plusDays(7), projectId);

        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> milestoneService.createMilestone(dto))
            .isInstanceOf(org.lab.exception.ResourceNotFoundException.class)
            .hasMessageContaining("Project with id " + projectId + " not found");
    }

    @Test
    void createMilestone_shouldThrowException_whenActiveMilestoneExists() {
        UUID projectId = UUID.randomUUID();
        CreateMilestoneDto dto = new CreateMilestoneDto("M2", LocalDate.now(), LocalDate.now().plusDays(7), projectId);
        Milestone activeMilestone = Milestone.builder().status(MilestoneStatus.ACTIVE).build();
        Project project = Project.builder().id(projectId).name("Project A").milestones(Set.of(activeMilestone)).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> milestoneService.createMilestone(dto))
            .isInstanceOf(BusinessValidationException.class)
            .hasMessageContaining("Project Project A already has an active milestone");
    }

    @Test
    void createMilestone_shouldThrowException_whenOpenMilestoneExists() {
        UUID projectId = UUID.randomUUID();
        CreateMilestoneDto dto = new CreateMilestoneDto("M2", LocalDate.now(), LocalDate.now().plusDays(7), projectId);
        Milestone openMilestone = Milestone.builder().status(MilestoneStatus.OPEN).build();
        Project project = Project.builder().id(projectId).name("Project A").milestones(Set.of(openMilestone)).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> milestoneService.createMilestone(dto))
            .isInstanceOf(BusinessValidationException.class)
            .hasMessageContaining("Project Project A already has an active milestone");
    }

    @Test
    void updateStatus_shouldUpdate_whenClosingAndAllTicketsCompleted() {
        UUID milestoneId = UUID.randomUUID();
        Ticket completedTicket = Ticket.builder().status(TicketStatus.COMPLETED).build();
        Milestone milestone = Milestone.builder().id(milestoneId).name("M1").tickets(Set.of(completedTicket)).status(MilestoneStatus.ACTIVE).build();
        MilestoneDto expectedDto = new MilestoneDto(milestoneId, "M1", null, null, MilestoneStatus.CLOSED, null);

        when(milestoneRepository.findById(milestoneId)).thenReturn(Optional.of(milestone));
        when(milestoneRepository.save(milestone)).thenReturn(milestone);
        when(mapper.toDto(milestone)).thenReturn(expectedDto);

        MilestoneDto result = milestoneService.updateStatus(milestoneId, MilestoneStatus.CLOSED);

        assertThat(result.status()).isEqualTo(MilestoneStatus.CLOSED);
        verify(milestoneRepository).save(milestone);
    }

    @Test
    void updateStatus_shouldUpdate_whenNotClosing() {
        UUID milestoneId = UUID.randomUUID();
        Milestone milestone = Milestone.builder().id(milestoneId).name("M1").status(MilestoneStatus.OPEN).build();
        MilestoneDto expectedDto = new MilestoneDto(milestoneId, "M1", null, null, MilestoneStatus.ACTIVE, null);

        when(milestoneRepository.findById(milestoneId)).thenReturn(Optional.of(milestone));
        when(milestoneRepository.save(milestone)).thenReturn(milestone);
        when(mapper.toDto(milestone)).thenReturn(expectedDto);

        MilestoneDto result = milestoneService.updateStatus(milestoneId, MilestoneStatus.ACTIVE);

        assertThat(result.status()).isEqualTo(MilestoneStatus.ACTIVE);
        verify(milestoneRepository).save(milestone);
    }

    @Test
    void updateStatus_shouldThrowException_whenMilestoneNotFound() {
        UUID milestoneId = UUID.randomUUID();

        when(milestoneRepository.findById(milestoneId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> milestoneService.updateStatus(milestoneId, MilestoneStatus.CLOSED))
            .isInstanceOf(org.lab.exception.ResourceNotFoundException.class)
            .hasMessageContaining("Milestone with id " + milestoneId + " not found");
    }

    @Test
    void updateStatus_shouldThrowException_whenClosingAndTicketsNotCompleted() {
        UUID milestoneId = UUID.randomUUID();
        Ticket activeTicket = Ticket.builder().status(TicketStatus.IN_PROGRESS).build();
        Milestone milestone = Milestone.builder().id(milestoneId).name("M1").tickets(Set.of(activeTicket)).status(MilestoneStatus.ACTIVE).build();

        when(milestoneRepository.findById(milestoneId)).thenReturn(Optional.of(milestone));

        assertThatThrownBy(() -> milestoneService.updateStatus(milestoneId, MilestoneStatus.CLOSED))
            .isInstanceOf(BusinessValidationException.class)
            .hasMessageContaining("Cannot close milestone M1: not all tickets are completed");
    }
}
