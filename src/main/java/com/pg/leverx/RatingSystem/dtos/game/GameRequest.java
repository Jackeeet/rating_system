package com.pg.leverx.RatingSystem.dtos.game;

import java.util.List;
import java.util.UUID;

public record GameRequest(UUID existingGameId, String newTitle, String newDescription,
                          List<GameCategoryRequest> newGameCategories) {
}
