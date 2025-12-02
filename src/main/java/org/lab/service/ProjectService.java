package org.lab.service;

import lombok.RequiredArgsConstructor;
import org.lab.dto.CreateProjectDto;
import org.lab.dto.ProjectDto;
import org.lab.exception.ResourceNotFoundException;
import org.lab.mapper.ProjectMapper;
import org.lab.model.Project;
import org.lab.model.Role;
import org.lab.model.User;
import org.lab.repository.ProjectRepository;
import org.lab.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMapper mapper;

    @Transactional
    public ProjectDto createProject(CreateProjectDto dto) {
        User manager = userRepository.findById(dto.managerId())
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Manager with id %s not found", dto.managerId())));
        
        if (manager.getRole() != Role.MANAGER) {
            throw new IllegalArgumentException(String.format("User %s is not a manager", manager.getUsername()));
        }

        Project project = Project.builder()
            .name(dto.name())
            .description(dto.description())
            .manager(manager)
            .build();

        return mapper.toDto(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public List<ProjectDto> getAllProjects() {
        return projectRepository.findAll().stream()
            .map(mapper::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public ProjectDto getProject(UUID id) {
        return projectRepository.findById(id)
            .map(mapper::toDto)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Project with id %s not found", id)));
    }

    @Transactional
    public void setTeamLead(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Project with id %s not found", projectId)));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("User with id %s not found", userId)));

        if (user.getRole() != Role.TEAMLEAD) {
            throw new IllegalArgumentException(String.format("User %s is not a TeamLead", user.getUsername()));
        }

        project.setTeamLead(user);
        projectRepository.save(project);
    }

    @Transactional
    public void addDeveloper(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Project with id %s not found", projectId)));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("User with id %s not found", userId)));

        if (user.getRole() != Role.DEVELOPER) {
            throw new IllegalArgumentException(String.format("User %s is not a Developer", user.getUsername()));
        }

        project.getDevelopers().add(user);
        projectRepository.save(project);
    }

    @Transactional
    public void addTester(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("Project with id %s not found", projectId)));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(String.format("User with id %s not found", userId)));

        if (user.getRole() != Role.TESTER) {
            throw new IllegalArgumentException(String.format("User %s is not a Tester", user.getUsername()));
        }

        project.getTesters().add(user);
        projectRepository.save(project);
    }
}
