package com.marketlenz.auth.dto;

import jakarta.validation.constraints.*;

import java.util.UUID;

public class AuthDtos {
    public record RegisterRequest(@NotBlank String userName, @Email @NotBlank String userEmail,
                                  @NotBlank @Size(min = 8) String userPassword) {
    }

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {
    }

    public record UserResponse(UUID userId, String userName, String email) {
    }

    public record LoginResponse(UUID userId, String userName, String email, String token, String tokenType,
                                long expiresIn) {
    }
}
