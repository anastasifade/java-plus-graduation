package ru.practicum.core.users.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.common.dto.user.UserShortDto;
import ru.practicum.common.logging.Loggable;
import ru.practicum.core.users.dto.NewUserRequest;
import ru.practicum.core.users.dto.UserDto;
import ru.practicum.core.users.exception.ConflictException;
import ru.practicum.core.users.exception.NotFoundException;
import ru.practicum.core.users.mapper.UserMapper;
import ru.practicum.core.users.model.User;
import ru.practicum.core.users.repository.UserRepository;

import java.util.List;

@Slf4j
@Service
@Loggable
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository repository;

    @Override
    public List<UserDto> getUsers(List<Long> ids) {
        return repository.findAllById(ids)
                .stream()
                .map(UserMapper::toFullDto)
                .toList();
    }

    @Override
    public List<UserDto> getUsers(int from, int size) {
        return repository.findAll(from, size)
                .stream()
                .map(UserMapper::toFullDto)
                .toList();
    }

    @Override
    public UserShortDto getById(Long userId) {
        User user = repository.findById(userId)
                .orElseThrow(() -> new NotFoundException(String.format("User [id=%d] not found.", userId)));

        return UserMapper.toShortDto(user);
    }

    @Override
    @Transactional
    public UserDto createUser(NewUserRequest dto) {
        if (repository.existsByEmailIgnoreCase(dto.email().trim())) {
            throw new ConflictException(String.format("Email [%s] already exists.", dto.email()));
        }

        User user = UserMapper.toUser(dto);
        user = repository.save(user);

        log.info("New user created. Id: {}.", user.getId());

        return UserMapper.toFullDto(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException(String.format("User [id=%d] not found.", id));
        }

        repository.deleteById(id);

        log.info("User [id={}] removed.", id);
    }
}
