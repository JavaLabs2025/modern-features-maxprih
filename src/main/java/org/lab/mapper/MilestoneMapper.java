package org.lab.mapper;

import org.lab.dto.MilestoneDto;
import org.lab.model.Milestone;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MilestoneMapper {
    @Mapping(target = "projectId", source = "project.id")
    MilestoneDto toDto(Milestone milestone);
}
