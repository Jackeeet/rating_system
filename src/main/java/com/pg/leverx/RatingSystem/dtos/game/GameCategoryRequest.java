package com.pg.leverx.RatingSystem.dtos.game;

import com.pg.leverx.RatingSystem.validation.ValidGameCategoryRef;

import java.util.UUID;

@ValidGameCategoryRef
public record GameCategoryRequest(
        UUID existingCategoryId,
        String newCategoryTitle
) {
}
