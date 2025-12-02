package org.lab.mapper;

import org.lab.dto.UserDto;
import org.lab.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
}
