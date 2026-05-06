package com.wallet.payzen.services;

import com.wallet.payzen.dto.request.CreateUserRequest;
import com.wallet.payzen.dto.request.PatchUserRequest;
import com.wallet.payzen.dto.response.UserResponse;
import com.wallet.payzen.entity.User;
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




public  UserResponse getUserByEmail(String email){

      return  userRepository.findByEmail(email)
              .map(userMapper::toResponse)
              .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
}


public UserResponse getUserByName(String name){
        return userRepository.findByName(name)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with name: " + name));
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

    public UserResponse updateUser(UUID id, CreateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        if (!user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }
        userMapper.applyUpdate(request, user);
        return userMapper.toResponse(userRepository.save(user));
    }




    public UserResponse patchUser(UUID id, PatchUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        if (request.email() != null && !user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }
        userMapper.applyPatch(request, user);
        return userMapper.toResponse(userRepository.save(user));
    }
}
