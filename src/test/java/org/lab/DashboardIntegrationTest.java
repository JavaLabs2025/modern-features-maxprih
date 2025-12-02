package org.lab;

import org.junit.jupiter.api.Test;
import org.lab.dto.CreateBugReportDto;
import org.lab.dto.CreateMilestoneDto;
import org.lab.dto.CreateProjectDto;
import org.lab.dto.CreateTicketDto;
import org.lab.dto.MilestoneDto;
import org.lab.dto.ProjectDto;
import org.lab.model.Role;
import org.lab.model.User;
import org.lab.repository.UserRepository;
import org.lab.service.BugReportService;
import org.lab.service.DashboardService;
import org.lab.service.MilestoneService;
import org.lab.service.ProjectService;
import org.lab.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DirtiesContext
class DashboardIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private MilestoneService milestoneService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private BugReportService bugReportService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldAggregateProjectStats() {
        User manager = createUser("manager_dash", Role.MANAGER);
        User tester = createUser("tester_dash", Role.TESTER);

        ProjectDto project = projectService.createProject(
            new CreateProjectDto("Dash Project", "Stats Test", manager.getId())
        );

        MilestoneDto milestone = milestoneService.createMilestone(
            new CreateMilestoneDto("M1", LocalDate.now(), LocalDate.now().plusDays(7), project.id())
        );

        ticketService.createTicket(new CreateTicketDto("T1", "Desc", project.id(), milestone.id()));
        ticketService.createTicket(new CreateTicketDto("T2", "Desc", project.id(), milestone.id()));

        bugReportService.createBugReport(new CreateBugReportDto("B1", "Desc", project.id()), tester.getId());

        DashboardService.ProjectDashboard dashboard = dashboardService.getProjectDashboard(project.id());

        assertThat(dashboard).isNotNull();
        assertThat(dashboard.project().id()).isEqualTo(project.id());
        assertThat(dashboard.totalTickets()).isEqualTo(2);
        assertThat(dashboard.totalBugs()).isEqualTo(1);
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
