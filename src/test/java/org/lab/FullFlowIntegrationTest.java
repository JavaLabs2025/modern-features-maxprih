package org.lab;

import org.junit.jupiter.api.Test;
import org.lab.dto.BugReportDto;
import org.lab.dto.CreateBugReportDto;
import org.lab.dto.CreateMilestoneDto;
import org.lab.dto.CreateProjectDto;
import org.lab.dto.CreateTicketDto;
import org.lab.dto.MilestoneDto;
import org.lab.dto.ProjectDto;
import org.lab.dto.TicketDto;
import org.lab.model.BugReportStatus;
import org.lab.model.MilestoneStatus;
import org.lab.model.Role;
import org.lab.model.TicketStatus;
import org.lab.model.User;
import org.lab.repository.UserRepository;
import org.lab.service.BugReportService;
import org.lab.service.MilestoneService;
import org.lab.service.ProjectService;
import org.lab.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DirtiesContext
class FullFlowIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private MilestoneService milestoneService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private BugReportService bugReportService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldExecuteFullProjectLifecycle() {
        User manager = createUser("manager_flow", Role.MANAGER);
        User teamLead = createUser("teamlead_flow", Role.TEAMLEAD);
        User developer = createUser("dev_flow", Role.DEVELOPER);
        User tester = createUser("tester_flow", Role.TESTER);

        CreateProjectDto createProjectDto = new CreateProjectDto("Flow Project", "Full Lifecycle Project", manager.getId());
        ProjectDto project = projectService.createProject(createProjectDto);
        assertThat(project).isNotNull();

        projectService.setTeamLead(project.id(), teamLead.getId());
        ProjectDto updatedProject = projectService.getProject(project.id());
        assertThat(updatedProject.teamLead().id()).isEqualTo(teamLead.getId());

        CreateMilestoneDto createMilestoneDto = new CreateMilestoneDto("Milestone 1", LocalDate.now(), LocalDate.now().plusDays(14), project.id());
        MilestoneDto milestone = milestoneService.createMilestone(createMilestoneDto);
        assertThat(milestone).isNotNull();
        assertThat(milestone.status()).isEqualTo(MilestoneStatus.OPEN);

        CreateTicketDto createTicketDto = new CreateTicketDto("Feature X", "Implement Feature X", project.id(), milestone.id());
        TicketDto ticket = ticketService.createTicket(createTicketDto);
        assertThat(ticket).isNotNull();
        assertThat(ticket.status()).isEqualTo(TicketStatus.NEW);

        projectService.addDeveloper(project.id(), developer.getId());
        ticketService.assignDeveloper(ticket.id(), developer.getId());
        TicketDto updatedTicket = ticketService.updateStatus(ticket.id(), TicketStatus.COMPLETED);
        assertThat(updatedTicket.status()).isEqualTo(TicketStatus.COMPLETED);

        CreateBugReportDto createBugDto = new CreateBugReportDto("Bug in X", "Feature X crashes", project.id());
        BugReportDto bug = bugReportService.createBugReport(createBugDto, tester.getId());
        assertThat(bug).isNotNull();
        assertThat(bug.status()).isEqualTo(BugReportStatus.NEW);

        BugReportDto fixedBug = bugReportService.updateStatus(bug.id(), BugReportStatus.FIXED);
        assertThat(fixedBug.status()).isEqualTo(BugReportStatus.FIXED);

        MilestoneDto closedMilestone = milestoneService.updateStatus(milestone.id(), MilestoneStatus.CLOSED);
        assertThat(closedMilestone.status()).isEqualTo(MilestoneStatus.CLOSED);

        User dev2 = createUser("dev2_flow", Role.DEVELOPER);
        projectService.addDeveloper(project.id(), dev2.getId());
        updatedProject = projectService.getProject(project.id());
        assertThat(updatedProject.developers()).hasSize(2);

        CreateMilestoneDto createMilestone2Dto = new CreateMilestoneDto("Milestone 2", LocalDate.now().plusDays(15), LocalDate.now().plusDays(30), project.id());
        MilestoneDto milestone2 = milestoneService.createMilestone(createMilestone2Dto);
        assertThat(milestone2).isNotNull();

        CreateTicketDto createTicket2Dto = new CreateTicketDto("Feature Y", "Implement Y", project.id(), milestone2.id());
        TicketDto ticket2 = ticketService.createTicket(createTicket2Dto);
        assertThat(ticket2).isNotNull();
        
        ticketService.assignDeveloper(ticket2.id(), dev2.getId());
        TicketDto updatedTicket2 = ticketService.updateStatus(ticket2.id(), TicketStatus.IN_PROGRESS);
        assertThat(updatedTicket2.status()).isEqualTo(TicketStatus.IN_PROGRESS);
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
