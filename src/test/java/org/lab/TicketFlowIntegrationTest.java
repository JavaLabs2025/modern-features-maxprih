package org.lab;

import org.junit.jupiter.api.Test;
import org.lab.dto.CreateMilestoneDto;
import org.lab.dto.CreateProjectDto;
import org.lab.dto.CreateTicketDto;
import org.lab.dto.MilestoneDto;
import org.lab.dto.ProjectDto;
import org.lab.dto.TicketDto;
import org.lab.model.Role;
import org.lab.model.TicketStatus;
import org.lab.model.User;
import org.lab.repository.UserRepository;
import org.lab.service.MilestoneService;
import org.lab.service.ProjectService;
import org.lab.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DirtiesContext
class TicketFlowIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private MilestoneService milestoneService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldManageTicketLifecycle() {
        User manager = createUser("manager_ticket", Role.MANAGER);
        User developer = createUser("dev_ticket", Role.DEVELOPER);
        
        ProjectDto project = projectService.createProject(
            new CreateProjectDto("Ticket Project", "Desc", manager.getId())
        );
        projectService.addDeveloper(project.id(), developer.getId());

        MilestoneDto milestone = milestoneService.createMilestone(
            new CreateMilestoneDto("M1", LocalDate.now(), LocalDate.now().plusDays(7), project.id())
        );

        CreateTicketDto createTicketDto = new CreateTicketDto("Ticket A", "Implement A", project.id(), milestone.id());
        TicketDto ticket = ticketService.createTicket(createTicketDto);

        assertThat(ticket).isNotNull();
        assertThat(ticket.status()).isEqualTo(TicketStatus.NEW);
        assertThat(ticket.milestoneId()).isEqualTo(milestone.id());
        assertThat(ticket.title()).isEqualTo("Ticket A");
        assertThat(ticket.description()).isEqualTo("Implement A");

        ticketService.assignDeveloper(ticket.id(), developer.getId());
        
        TicketDto inProgressTicket = ticketService.updateStatus(ticket.id(), TicketStatus.IN_PROGRESS);
        assertThat(inProgressTicket.status()).isEqualTo(TicketStatus.IN_PROGRESS);
        
        TicketDto completedTicket = ticketService.updateStatus(inProgressTicket.id(), TicketStatus.COMPLETED);
        assertThat(completedTicket.status()).isEqualTo(TicketStatus.COMPLETED);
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
