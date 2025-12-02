package org.lab.repository;

import org.lab.model.Milestone;
import org.lab.model.MilestoneStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MilestoneRepository extends JpaRepository<Milestone, UUID> {
    Optional<Milestone> findByProjectIdAndStatus(UUID projectId, MilestoneStatus status);
}
