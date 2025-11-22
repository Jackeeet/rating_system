package com.pg.leverx.RatingSystem.dtos.comment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CommentWithSellerRequest(
        @NotNull(message = "Missing required field 'comment'.")
        @Valid
        CommentRequest comment,

        @NotBlank(message = "Missing or blank required field 'firstName'.")
        String firstName,

        @NotBlank(message = "Missing or blank required field 'lastName'.")
        String lastName,

        @NotNull(message = "Missing required field 'email'.")
        @Email(message = "The provided email is invalid.")
        String email
) {
}
