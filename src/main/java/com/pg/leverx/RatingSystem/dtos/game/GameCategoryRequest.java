package com.pg.leverx.RatingSystem.dtos.game;

import java.util.UUID;

public record GameCategoryRequest(UUID existingCategoryId, String newCategoryTitle) {
}
