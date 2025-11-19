package com.pg.leverx.RatingSystem.services.game;

import com.pg.leverx.RatingSystem.dtos.game.GameCategoryRequest;
import com.pg.leverx.RatingSystem.dtos.game.GameRequest;
import com.pg.leverx.RatingSystem.exceptions.NotFoundException;
import com.pg.leverx.RatingSystem.models.game.Game;
import com.pg.leverx.RatingSystem.repositories.game.GameRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.Supplier;

@Service
public class GameService {
    private final GameRepository gameRepository;
    private final GameCategoryService categoryService;

    public GameService(GameRepository gameRepository, GameCategoryService categoryService) {
        this.gameRepository = gameRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public Game getOrCreate(GameRequest gameRequest) {
        checkGameRequest(gameRequest);

        UUID gameId = gameRequest.existingGameId();
        if (gameId != null) {
            return this.gameRepository.findById(gameId).orElseThrow(noGameFoundException(gameId));
        }

        Game game = new Game(gameRequest.newTitle().trim(), gameRequest.newDescription().trim());
        for (GameCategoryRequest c : gameRequest.newGameCategories()) {
            game.addCategory(this.categoryService.getOrCreate(c));
        }
        return this.gameRepository.save(game);
    }

    private Supplier<NotFoundException> noGameFoundException(UUID gameId) {
        return () -> new NotFoundException("Game", gameId);
    }

    private void checkGameRequest(GameRequest gameRequest) {
        if (gameRequest.existingGameId() != null) {
            checkExistingGameRequest(gameRequest);
        } else {
            checkNewGameRequest(gameRequest);
        }
    }

    private void checkExistingGameRequest(GameRequest gameRequest) {
        if (gameRequest.newTitle() != null ||
                gameRequest.newDescription() != null ||
                gameRequest.newGameCategories() != null
        ) {
            throw new IllegalArgumentException("Expected either an existing game id or data for a new game");
        }
    }

    private void checkNewGameRequest(GameRequest gameRequest) {
        if (gameRequest.newTitle() == null) {
            throw new IllegalArgumentException("Expected a game title");
        }
        if (this.gameRepository.existsByTitle(gameRequest.newTitle().trim())) {
            throw new IllegalArgumentException(
                    "A game with the title '" + gameRequest.newTitle().trim() + "' already exists"
            );
        }
        if (gameRequest.newDescription() == null) {
            throw new IllegalArgumentException("Expected a game description");
        }
        if (gameRequest.newGameCategories() == null) {
            throw new IllegalArgumentException("Expected a list of game categories");
        }
    }
}
