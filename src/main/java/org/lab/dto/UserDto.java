package org.lab.dto;

import org.lab.model.Role;
import java.util.UUID;

public record UserDto(UUID id, String username, String email, Role role) {}
