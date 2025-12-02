package org.lab.dto;

import java.util.Set;
import java.util.UUID;

public record ProjectDto(
    UUID id,
    String name,
    String description,
    UserDto manager,
    UserDto teamLead,
    Set<UserDto> developers,
    Set<UserDto> testers
) {}

