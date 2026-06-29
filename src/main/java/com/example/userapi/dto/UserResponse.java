package com.example.userapi.dto;

import com.example.userapi.domain.Role;
import com.example.userapi.domain.User;
import java.time.Instant;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Role role,
        Instant createdDate
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedDate()
        );
    }
}
