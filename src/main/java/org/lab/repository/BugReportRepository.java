package org.lab.repository;

import org.lab.model.BugReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BugReportRepository extends JpaRepository<BugReport, UUID> {
    long countByProjectId(UUID projectId);
}
