package ru.practicum.users.service;

import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.users.dto.NewUserRequest;
import ru.practicum.users.dto.UserDto;

import java.util.List;

public interface UserService {
    List<UserDto> getUsers(List<Long> ids);

    UserShortDto getById(Long userId);

    List<UserDto> getUsers(int from, int size);

    UserDto createUser(NewUserRequest dto);

    void deleteUser(Long id);
}
