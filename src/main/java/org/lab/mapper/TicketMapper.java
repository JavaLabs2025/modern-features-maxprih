package org.lab.mapper;

import org.lab.dto.TicketDto;
import org.lab.model.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface TicketMapper {
    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "milestoneId", source = "milestone.id")
    TicketDto toDto(Ticket ticket);
}
