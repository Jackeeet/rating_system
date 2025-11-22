package com.pg.leverx.RatingSystem.dtos.auth;

import com.pg.leverx.RatingSystem.validation.ValidPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PasswordResetRequest(
        @NotBlank(message = "Missing or blank required field 'resetCode'.")
        @Size(min = 8, max = 8, message = "The reset code contains 8 symbols.")
        String resetCode,

        @NotNull(message = "Missing required field 'newPassword'.")
        @ValidPassword
        String newPassword
) {
}
