package com.wallet.payzen.services;

import com.wallet.payzen.dto.request.CreateUserRequest;
import com.wallet.payzen.dto.response.UserResponse;
import com.wallet.payzen.erros.EmailAlreadyExistsException;
import com.wallet.payzen.erros.ResourceNotFoundException;
import com.wallet.payzen.mapper.UserMapper;
import com.wallet.payzen.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }
        return userMapper.toResponse(userRepository.save(userMapper.toEntity(request)));
    }

    public UserResponse getUserById(UUID id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }
}
