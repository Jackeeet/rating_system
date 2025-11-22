package com.pg.leverx.RatingSystem.dtos.user;

import com.pg.leverx.RatingSystem.validation.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserRequest(
        @NotBlank(message = "Missing or blank required field 'firstName'.")
        String firstName,

        @NotBlank(message = "Missing or blank required field 'lastName'.")
        String lastName,

        @NotNull(message = "Missing required field 'email'.")
        @Email(message = "The provided email is invalid.")
        String email,

        @NotNull(message = "Missing required field 'password'")
        @ValidPassword
        String password
) {
}
