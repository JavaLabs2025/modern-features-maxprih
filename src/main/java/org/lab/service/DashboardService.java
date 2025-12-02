package org.lab.service;

import lombok.RequiredArgsConstructor;
import org.lab.dto.ProjectDto;
import org.lab.mapper.ProjectMapper;
import org.lab.repository.BugReportRepository;
import org.lab.repository.ProjectRepository;
import org.lab.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.concurrent.StructuredTaskScope;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final ProjectRepository projectRepository;
    private final TicketRepository ticketRepository;
    private final BugReportRepository bugReportRepository;
    private final ProjectMapper mapper;

    public record ProjectDashboard(
        ProjectDto project,
        long totalTickets,
        long totalBugs
    ) {}

    @Transactional(readOnly = true)
    public ProjectDashboard getProjectDashboard(UUID projectId) {
        try (var scope = StructuredTaskScope.open()) {
            
            var projectTask = scope.fork(() -> projectRepository.findById(projectId)
                .map(mapper::toDto)
                .orElseThrow(() -> new RuntimeException(String.format("Project %s not found", projectId))));
                
            var ticketCountTask = scope.fork(() -> ticketRepository.countByProjectId(projectId));

            var bugCountTask = scope.fork(() -> bugReportRepository.countByProjectId(projectId));

            scope.join();

            return new ProjectDashboard(
                projectTask.get(),
                ticketCountTask.get(),
                bugCountTask.get()
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while fetching dashboard data", e);
        } catch (StructuredTaskScope.FailedException e) {
            throw new RuntimeException("Failed to fetch dashboard data", e.getCause());
        }
    }
}
