package com.pg.leverx.RatingSystem.dtos.game;

import java.util.List;
import java.util.UUID;

public record GameResponse(UUID id, String title,
                           String description, List<GameCategoryResponse> categories) {
}
