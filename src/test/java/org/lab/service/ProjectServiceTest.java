package org.lab.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lab.dto.CreateProjectDto;
import org.lab.dto.ProjectDto;
import org.lab.exception.ResourceNotFoundException;
import org.lab.mapper.ProjectMapper;
import org.lab.model.Project;
import org.lab.model.Role;
import org.lab.model.User;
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
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProjectMapper mapper;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void createProject_shouldCreateProject_whenManagerExistsAndIsManager() {
        UUID managerId = UUID.randomUUID();
        CreateProjectDto dto = new CreateProjectDto("Project A", "Description A", managerId);
        User manager = User.builder().id(managerId).username("manager").role(Role.MANAGER).build();
        Project project = Project.builder().id(UUID.randomUUID()).name("Project A").manager(manager).build();
        ProjectDto expectedDto = new ProjectDto(project.getId(), "Project A", "Description A", null, null, null, null);

        when(userRepository.findById(managerId)).thenReturn(Optional.of(manager));
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(mapper.toDto(project)).thenReturn(expectedDto);

        ProjectDto result = projectService.createProject(dto);

        assertThat(result).isEqualTo(expectedDto);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void createProject_shouldThrowException_whenManagerNotFound() {
        UUID managerId = UUID.randomUUID();
        CreateProjectDto dto = new CreateProjectDto("Project A", "Description A", managerId);

        when(userRepository.findById(managerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.createProject(dto))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Manager with id " + managerId + " not found");
    }

    @Test
    void createProject_shouldThrowException_whenUserIsNotManager() {
        UUID userId = UUID.randomUUID();
        CreateProjectDto dto = new CreateProjectDto("Project A", "Description A", userId);
        User user = User.builder().id(userId).username("user").role(Role.DEVELOPER).build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> projectService.createProject(dto))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("User user is not a manager");
    }

    @Test
    void getProject_shouldReturnProject_whenExists() {
        UUID projectId = UUID.randomUUID();
        Project project = Project.builder().id(projectId).name("Project A").build();
        ProjectDto expectedDto = new ProjectDto(projectId, "Project A", "Description A", null, null, null, null);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(mapper.toDto(project)).thenReturn(expectedDto);

        ProjectDto result = projectService.getProject(projectId);

        assertThat(result).isEqualTo(expectedDto);
    }

    @Test
    void getProject_shouldThrowException_whenNotFound() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getProject(projectId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Project with id " + projectId + " not found");
    }

    @Test
    void setTeamLead_shouldSetTeamLead_whenUserIsTeamLead() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = Project.builder().id(projectId).build();
        User teamLead = User.builder().id(userId).username("lead").role(Role.TEAMLEAD).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(userRepository.findById(userId)).thenReturn(Optional.of(teamLead));

        projectService.setTeamLead(projectId, userId);

        assertThat(project.getTeamLead()).isEqualTo(teamLead);
        verify(projectRepository).save(project);
    }

    @Test
    void setTeamLead_shouldThrowException_whenProjectNotFound() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.setTeamLead(projectId, userId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Project with id " + projectId + " not found");
    }

    @Test
    void setTeamLead_shouldThrowException_whenUserNotFound() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = Project.builder().id(projectId).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.setTeamLead(projectId, userId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("User with id " + userId + " not found");
    }

    @Test
    void setTeamLead_shouldThrowException_whenUserIsNotTeamLead() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = Project.builder().id(projectId).build();
        User user = User.builder().id(userId).username("user").role(Role.DEVELOPER).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> projectService.setTeamLead(projectId, userId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("User user is not a TeamLead");
    }

    @Test
    void addDeveloper_shouldAddDeveloper_whenUserIsDeveloper() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = Project.builder().id(projectId).build();
        User developer = User.builder().id(userId).username("dev").role(Role.DEVELOPER).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(userRepository.findById(userId)).thenReturn(Optional.of(developer));

        projectService.addDeveloper(projectId, userId);

        assertThat(project.getDevelopers()).contains(developer);
        verify(projectRepository).save(project);
    }

    @Test
    void addDeveloper_shouldThrowException_whenProjectNotFound() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.addDeveloper(projectId, userId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Project with id " + projectId + " not found");
    }

    @Test
    void addDeveloper_shouldThrowException_whenUserNotFound() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = Project.builder().id(projectId).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.addDeveloper(projectId, userId))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("User with id " + userId + " not found");
    }

    @Test
    void addDeveloper_shouldThrowException_whenUserIsNotDeveloper() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Project project = Project.builder().id(projectId).build();
        User user = User.builder().id(userId).username("user").role(Role.TESTER).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> projectService.addDeveloper(projectId, userId))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("User user is not a Developer");
    }
}
