package com.pg.leverx.RatingSystem.repositories.game;

import com.pg.leverx.RatingSystem.models.game.GameCategory;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface GameCategoryRepository extends CrudRepository<GameCategory, UUID> {
    boolean existsByTitle(String title);
}
