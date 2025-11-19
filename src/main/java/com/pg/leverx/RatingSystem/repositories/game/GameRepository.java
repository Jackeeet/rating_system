package com.pg.leverx.RatingSystem.repositories.game;

import com.pg.leverx.RatingSystem.models.game.Game;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface GameRepository extends CrudRepository<Game, UUID> {
    boolean existsByTitle(String title);
}
