package com.pg.leverx.RatingSystem.dtos.user;

import com.pg.leverx.RatingSystem.models.user.UserRole;

import java.util.UUID;

public record UserResponse(UUID id, String firstName, String lastName, String email, UserRole role,
                           Boolean enabled, Boolean approved) {
}
