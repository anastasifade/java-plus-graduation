package ru.practicum.core.users.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.core.users.dto.NewUserRequest;
import ru.practicum.core.users.dto.UserDto;
import ru.practicum.core.users.model.User;

@UtilityClass
public class UserMapper {

    public UserDto toFullDto(User user) {
        return new UserDto(user.getId(), user.getName(), user.getEmail());
    }

    public UserShortDto toShortDto(User user) {
        return new UserShortDto(user.getId(), user.getName());
    }

    public User toUser(NewUserRequest dto) {
        User user = new User();
        user.setName(dto.name().trim());
        user.setEmail(dto.email().trim());
        return user;
    }
}
