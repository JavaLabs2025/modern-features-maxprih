package org.lab.mapper;

import org.lab.dto.BugReportDto;
import org.lab.model.BugReport;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface BugReportMapper {
    @Mapping(target = "projectId", source = "project.id")
    BugReportDto toDto(BugReport bugReport);
}
