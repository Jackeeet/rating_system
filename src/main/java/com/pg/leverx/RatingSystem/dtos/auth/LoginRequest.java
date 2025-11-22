package com.pg.leverx.RatingSystem.dtos.auth;

import com.pg.leverx.RatingSystem.validation.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record LoginRequest(
        @NotNull(message = "Missing required field 'email'.")
        @Email(message = "The provided email is invalid.")
        String email,

        @NotNull(message = "Missing required field 'password'.")
        @ValidPassword
        String password
) {
}
