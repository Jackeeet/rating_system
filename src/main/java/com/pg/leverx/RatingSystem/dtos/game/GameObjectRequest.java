package com.pg.leverx.RatingSystem.dtos.game;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record GameObjectRequest(
        @NotNull(message = "Missing required field 'sellerId'.")
        UUID sellerId,

        @NotBlank(message = "Missing or blank required field 'title'.")
        String title,

        String text,

        @NotNull(message = "Missing required field 'game'.")
        @Valid
        GameRequest game
) {
}
