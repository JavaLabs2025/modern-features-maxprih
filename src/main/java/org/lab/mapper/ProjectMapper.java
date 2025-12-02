package org.lab.mapper;

import org.lab.dto.ProjectDto;
import org.lab.model.Project;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface ProjectMapper {
    ProjectDto toDto(Project project);
}
