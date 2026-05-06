package com.wallet.payzen.mapper;

import com.wallet.payzen.dto.request.CreateUserRequest;
import com.wallet.payzen.dto.request.PatchUserRequest;
import com.wallet.payzen.dto.response.UserResponse;
import com.wallet.payzen.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(CreateUserRequest request) {
        User user = new User();
        user.setEmail(request.email());
        user.setName(request.name());
        user.setPassword(request.password());
        return user;
    }

    public void applyUpdate(CreateUserRequest request, User user) {
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(request.password());
    }

    public void applyPatch(PatchUserRequest request, User user) {
        if (request.name() != null) user.setName(request.name());
        if (request.email() != null) user.setEmail(request.email());
        if (request.password() != null) user.setPassword(request.password());
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }
}
