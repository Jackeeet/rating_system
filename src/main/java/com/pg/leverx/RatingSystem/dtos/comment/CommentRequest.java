package com.pg.leverx.RatingSystem.dtos.comment;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CommentRequest(
        @NotNull(message = "Missing required field 'message'.")
        String message,

        @NotNull(message = "Missing required field 'rating'.")
        @Min(value = 1, message = "The rating must be greater than 0.")
        @Max(value = 5, message = "The maximum possible rating is 5.")
        Integer rating
) {
}
