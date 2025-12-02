package org.lab;

import org.junit.jupiter.api.Test;
import org.lab.dto.CreateProjectDto;
import org.lab.dto.ProjectDto;
import org.lab.model.Role;
import org.lab.model.User;
import org.lab.repository.UserRepository;
import org.lab.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DirtiesContext
class ProjectFlowIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldManageProjectLifecycle() {
        User manager = createUser("manager_proj", Role.MANAGER);
        User teamLead = createUser("lead_proj", Role.TEAMLEAD);
        User developer = createUser("dev_proj", Role.DEVELOPER);

        CreateProjectDto createDto = new CreateProjectDto("Flow Project", "Integration Test Project", manager.getId());
        ProjectDto project = projectService.createProject(createDto);
        
        assertThat(project).isNotNull();
        assertThat(project.name()).isEqualTo("Flow Project");
        assertThat(project.manager().username()).isEqualTo("manager_proj");

        projectService.setTeamLead(project.id(), teamLead.getId());
        ProjectDto updatedProject = projectService.getProject(project.id());
        assertThat(updatedProject.teamLead().id()).isEqualTo(teamLead.getId());

        projectService.addDeveloper(project.id(), developer.getId());
        updatedProject = projectService.getProject(project.id());
        assertThat(updatedProject.developers()).hasSize(1);
        assertThat(updatedProject.developers().iterator().next().username()).isEqualTo("dev_proj");
    }

    private User createUser(String username, Role role) {
        User user = User.builder()
            .id(UUID.randomUUID())
            .username(username)
            .email(username + "@test.com")
            .role(role)
            .build();
        return userRepository.save(user);
    }
}
