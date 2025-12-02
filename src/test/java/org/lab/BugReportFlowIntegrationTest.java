package org.lab;

import org.junit.jupiter.api.Test;
import org.lab.dto.BugReportDto;
import org.lab.dto.CreateBugReportDto;
import org.lab.dto.CreateProjectDto;
import org.lab.dto.ProjectDto;
import org.lab.model.BugReportStatus;
import org.lab.model.Role;
import org.lab.model.User;
import org.lab.repository.UserRepository;
import org.lab.service.BugReportService;
import org.lab.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DirtiesContext
class BugReportFlowIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private BugReportService bugReportService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldManageBugReportLifecycle() {
        User manager = createUser("manager_bug", Role.MANAGER);
        User tester = createUser("tester_bug", Role.TESTER);
        
        ProjectDto project = projectService.createProject(
            new CreateProjectDto("Bug Project", "Desc", manager.getId())
        );

        CreateBugReportDto createBugDto = new CreateBugReportDto("Critical Bug", "App crashes", project.id());
        BugReportDto bug = bugReportService.createBugReport(createBugDto, tester.getId());

        assertThat(bug).isNotNull();
        assertThat(bug.status()).isEqualTo(BugReportStatus.NEW);
        assertThat(bug.title()).isEqualTo("Critical Bug");
        assertThat(bug.description()).isEqualTo("App crashes");
        assertThat(bug.projectId()).isEqualTo(project.id());

        BugReportDto fixedBug = bugReportService.updateStatus(bug.id(), BugReportStatus.FIXED);
        assertThat(fixedBug.status()).isEqualTo(BugReportStatus.FIXED);
        assertThat(fixedBug.id()).isEqualTo(bug.id());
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
