package com.library.library_system.service;

import com.library.library_system.dto.UserRequestDTO;
import com.library.library_system.dto.UserResponseDTO;
import com.library.library_system.entity.User;
import com.library.library_system.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Page<UserResponseDTO> getAllUsers(Pageable pageable) {
        log.info("Get users: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return userRepository.findAll(pageable)
                .map(this::mapToResponseDTO);
    }

    public UserResponseDTO createUser(UserRequestDTO dto) {
        log.info("Create user: email={}", dto.getEmail());

        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());

        User savedUser = userRepository.save(user);
        log.info("User created: ID={}", savedUser.getId());

        return mapToResponseDTO(savedUser);
    }

    private UserResponseDTO mapToResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        return dto;
    }
}