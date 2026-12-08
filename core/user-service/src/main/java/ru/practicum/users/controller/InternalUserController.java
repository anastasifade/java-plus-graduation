package ru.practicum.users.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.common.logging.Loggable;
import ru.practicum.users.service.UserService;

@Loggable
@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class InternalUserController {

    private final UserService service;

    @GetMapping("/{userId}")
    public UserShortDto getById(@PathVariable Long userId) {
        return service.getById(userId);
    }
}
