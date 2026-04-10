package com.taskmanager.service;

import com.taskmanager.dto.CreateUserRequest;
import com.taskmanager.dto.UserDto;
import com.taskmanager.exception.BadRequestException;
import com.taskmanager.model.UserEntity;
import com.taskmanager.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserDto create(CreateUserRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            throw new BadRequestException("Email already in use: " + request.email());
        });

        UserEntity user = new UserEntity();
        user.setName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase());

        UserEntity saved = userRepository.save(user);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<UserDto> list() {
        return userRepository.findAll().stream()
            .map(this::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public UserEntity getEntity(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new com.taskmanager.exception.NotFoundException("User not found: " + id));
    }

    private UserDto toDto(UserEntity user) {
        return new UserDto(user.getId(), user.getName(), user.getEmail());
    }
}
