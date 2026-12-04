package ru.practicum.core.users.service;

import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.core.users.dto.NewUserRequest;
import ru.practicum.core.users.dto.UserDto;

import java.util.List;

public interface UserService {
    List<UserDto> getUsers(List<Long> ids);

    UserShortDto getById(Long userId);

    List<UserDto> getUsers(int from, int size);

    UserDto createUser(NewUserRequest dto);

    void deleteUser(Long id);
}
