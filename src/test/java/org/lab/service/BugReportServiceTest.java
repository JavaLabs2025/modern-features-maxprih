package org.lab.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BugReportServiceTest {

    @Mock
    private BugReportRepository bugReportRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BugReportMapper mapper;

    @InjectMocks
    private BugReportService bugReportService;

    @Test
    void createBugReport_shouldCreate_whenProjectAndReporterExist() {
        UUID projectId = UUID.randomUUID();
        UUID reporterId = UUID.randomUUID();
        CreateBugReportDto dto = new CreateBugReportDto("Bug 1", "Desc", projectId);
        Project project = Project.builder().id(projectId).build();
        User reporter = User.builder().id(reporterId).build();
        BugReport bugReport = BugReport.builder().id(UUID.randomUUID()).title("Bug 1").build();
        BugReportDto expectedDto = new BugReportDto(bugReport.getId(), "Bug 1", "Desc", BugReportStatus.NEW, projectId, null);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(userRepository.findById(reporterId)).thenReturn(Optional.of(reporter));
        when(bugReportRepository.save(any(BugReport.class))).thenReturn(bugReport);
        when(mapper.toDto(bugReport)).thenReturn(expectedDto);

        BugReportDto result = bugReportService.createBugReport(dto, reporterId);

        assertThat(result).isEqualTo(expectedDto);
        verify(bugReportRepository).save(any(BugReport.class));
    }

    @Test
    void createBugReport_shouldThrowException_whenProjectNotFound() {
        UUID projectId = UUID.randomUUID();
        UUID reporterId = UUID.randomUUID();
        CreateBugReportDto dto = new CreateBugReportDto("Bug 1", "Desc", projectId);

        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bugReportService.createBugReport(dto, reporterId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Project with id " + projectId + " not found");
    }

    @Test
    void createBugReport_shouldThrowException_whenReporterNotFound() {
        UUID projectId = UUID.randomUUID();
        UUID reporterId = UUID.randomUUID();
        CreateBugReportDto dto = new CreateBugReportDto("Bug 1", "Desc", projectId);
        Project project = Project.builder().id(projectId).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(userRepository.findById(reporterId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bugReportService.createBugReport(dto, reporterId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Reporter with id " + reporterId + " not found");
    }

    @Test
    void updateStatus_shouldUpdateStatus_whenExists() {
        UUID bugId = UUID.randomUUID();
        BugReport bugReport = BugReport.builder().id(bugId).status(BugReportStatus.NEW).build();
        BugReportDto expectedDto = new BugReportDto(bugId, "Bug 1", "Desc", BugReportStatus.FIXED, null, null);

        when(bugReportRepository.findById(bugId)).thenReturn(Optional.of(bugReport));
        when(bugReportRepository.save(bugReport)).thenReturn(bugReport);
        when(mapper.toDto(bugReport)).thenReturn(expectedDto);

        BugReportDto result = bugReportService.updateStatus(bugId, BugReportStatus.FIXED);

        assertThat(result.status()).isEqualTo(BugReportStatus.FIXED);
        verify(bugReportRepository).save(bugReport);
    }

    @Test
    void updateStatus_shouldThrowException_whenNotFound() {
        UUID bugId = UUID.randomUUID();
        when(bugReportRepository.findById(bugId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bugReportService.updateStatus(bugId, BugReportStatus.FIXED))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("BugReport with id " + bugId + " not found");
    }
}
