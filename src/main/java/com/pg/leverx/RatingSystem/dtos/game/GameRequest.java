package com.pg.leverx.RatingSystem.dtos.game;

import com.pg.leverx.RatingSystem.validation.ValidGameRef;

import java.util.List;
import java.util.UUID;

@ValidGameRef
public record GameRequest(
        UUID existingGameId,
        String newTitle, String newDescription, List<GameCategoryRequest> newGameCategories
) {
}
