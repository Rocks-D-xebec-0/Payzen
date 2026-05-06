package com.wallet.payzen.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record PatchUserRequest(
        String name,
        @Email String email,
        @Size(min = 8) String password
) {}
