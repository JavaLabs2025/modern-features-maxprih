package org.lab.service;

import lombok.RequiredArgsConstructor;
import org.lab.dto.BugReportDto;
import org.lab.dto.CreateBugReportDto;
import org.lab.exception.ResourceNotFoundException;
import org.lab.mapper.BugReportMapper;
import org.lab.model.BugReport;
import org.lab.model.BugReportStatus;
import org.lab.model.Project;
import org.lab.model.User;
import org.lab.repository.BugReportRepository;
import org.lab.repository.ProjectRepository;
import org.lab.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BugReportService {
    private final BugReportRepository bugReportRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final BugReportMapper mapper;

    @Transactional
    public BugReportDto createBugReport(CreateBugReportDto dto, UUID reporterId) {
        Project project = projectRepository.findById(dto.projectId())
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Project with id %s not found", dto.projectId())));
        
        User reporter = userRepository.findById(reporterId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Reporter with id %s not found", reporterId)));

        BugReport bugReport = BugReport.builder()
            .title(dto.title())
            .description(dto.description())
            .status(BugReportStatus.NEW)
            .project(project)
            .reporter(reporter)
            .build();

        return mapper.toDto(bugReportRepository.save(bugReport));
    }

    @Transactional
    public BugReportDto updateStatus(UUID bugReportId, BugReportStatus newStatus) {
        BugReport bugReport = bugReportRepository.findById(bugReportId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("BugReport with id %s not found", bugReportId)));
        
        BugReportStatus currentStatus = bugReport.getStatus();
        validateStatusTransition(currentStatus, newStatus);
        
        bugReport.setStatus(newStatus);
        return mapper.toDto(bugReportRepository.save(bugReport));
    }

    private void validateStatusTransition(BugReportStatus currentStatus, BugReportStatus newStatus) {
        boolean isValidTransition = switch (currentStatus) {
            case NEW -> newStatus == BugReportStatus.FIXED || newStatus == BugReportStatus.CLOSED;
            case FIXED -> newStatus == BugReportStatus.TESTED || newStatus == BugReportStatus.CLOSED;
            case TESTED -> newStatus == BugReportStatus.CLOSED || newStatus == BugReportStatus.FIXED;
            case CLOSED -> false;
        };

        if (!isValidTransition) {
            throw new IllegalArgumentException(
                String.format("Invalid status transition from %s to %s", currentStatus, newStatus)
            );
        }
    }
}
