package org.lab.service;

import lombok.RequiredArgsConstructor;
import org.lab.dto.CreateMilestoneDto;
import org.lab.dto.MilestoneDto;
import org.lab.exception.BusinessValidationException;
import org.lab.exception.ResourceNotFoundException;
import org.lab.mapper.MilestoneMapper;
import org.lab.model.Milestone;
import org.lab.model.MilestoneStatus;
import org.lab.model.Project;
import org.lab.model.TicketStatus;
import org.lab.repository.MilestoneRepository;
import org.lab.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MilestoneService {
    private final MilestoneRepository milestoneRepository;
    private final ProjectRepository projectRepository;
    private final MilestoneMapper mapper;

    @Transactional
    public MilestoneDto createMilestone(CreateMilestoneDto dto) {
        Project project = projectRepository.findById(dto.projectId())
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Project with id %s not found", dto.projectId())));

        boolean hasActiveMilestone = project.getMilestones().stream()
            .anyMatch(m -> m.getStatus() != MilestoneStatus.CLOSED);

        if (hasActiveMilestone) {
            throw new BusinessValidationException(String.format("Project %s already has an active milestone", project.getName()));
        }

        Milestone milestone = Milestone.builder()
            .name(dto.name())
            .startDate(dto.startDate())
            .endDate(dto.endDate())
            .status(MilestoneStatus.OPEN)
            .project(project)
            .build();

        return mapper.toDto(milestoneRepository.save(milestone));
    }

    @Transactional
    public MilestoneDto updateStatus(UUID milestoneId, MilestoneStatus newStatus) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Milestone with id %s not found", milestoneId)));

        MilestoneStatus currentStatus = milestone.getStatus();
        validateStatusTransition(milestone, currentStatus, newStatus);

        milestone.setStatus(newStatus);
        return mapper.toDto(milestoneRepository.save(milestone));
    }

    private void validateStatusTransition(Milestone milestone, MilestoneStatus currentStatus, MilestoneStatus newStatus) {
        switch (newStatus) {
            case CLOSED -> {
                boolean allTicketsCompleted = milestone.getTickets().stream()
                    .allMatch(t -> t.getStatus() == TicketStatus.COMPLETED);
                
                if (!allTicketsCompleted) {
                    throw new BusinessValidationException(
                        String.format("Cannot close milestone %s: not all tickets are completed", milestone.getName())
                    );
                }
            }
            case ACTIVE -> {
                if (currentStatus != MilestoneStatus.OPEN) {
                    throw new BusinessValidationException(
                        String.format("Milestone can only be activated from OPEN status, current status is %s", currentStatus)
                    );
                }
            }
            case OPEN -> {
                if (currentStatus == MilestoneStatus.CLOSED) {
                    throw new BusinessValidationException("Cannot reopen a closed milestone");
                }
            }
        }
    }
}
