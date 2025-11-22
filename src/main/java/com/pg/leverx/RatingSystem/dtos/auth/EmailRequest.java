package com.pg.leverx.RatingSystem.dtos.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailRequest(
        @NotBlank(message = "Missing or blank required field 'email'.")
        @Email(message = "The provided email is invalid.")
        String email
) {
}
