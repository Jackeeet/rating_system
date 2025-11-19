package com.pg.leverx.RatingSystem.mappers.game;

import com.pg.leverx.RatingSystem.dtos.game.GameCategoryResponse;
import com.pg.leverx.RatingSystem.models.game.GameCategory;
import org.springframework.stereotype.Component;

@Component
public class GameCategoryMapper {
    public GameCategoryResponse toGameCategoryResponse(GameCategory category) {
        if (category == null) {
            return null;
        }

        return new GameCategoryResponse(category.getId(), category.getTitle());
    }
}
