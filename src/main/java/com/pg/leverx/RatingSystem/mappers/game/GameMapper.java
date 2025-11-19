package com.pg.leverx.RatingSystem.mappers.game;

import com.pg.leverx.RatingSystem.dtos.game.GameResponse;
import com.pg.leverx.RatingSystem.models.game.Game;
import org.springframework.stereotype.Component;

@Component
public class GameMapper {
    private final GameCategoryMapper categoryMapper;

    public GameMapper(GameCategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    public GameResponse toGameResponse(Game game) {
        if (game == null) {
            return null;
        }

        return new GameResponse(
                game.getId(), game.getTitle(), game.getDescription(),
                game.getCategories().stream().map(this.categoryMapper::toGameCategoryResponse).toList()
        );
    }
}
