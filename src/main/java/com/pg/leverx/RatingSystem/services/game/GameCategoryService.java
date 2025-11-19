package com.pg.leverx.RatingSystem.services.game;

import com.pg.leverx.RatingSystem.dtos.game.GameCategoryRequest;
import com.pg.leverx.RatingSystem.exceptions.NotFoundException;
import com.pg.leverx.RatingSystem.models.game.GameCategory;
import com.pg.leverx.RatingSystem.repositories.game.GameCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.Supplier;

@Service
public class GameCategoryService {
    private final GameCategoryRepository categoryRepository;

    public GameCategoryService(GameCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public GameCategory getOrCreate(GameCategoryRequest c) {
        if (c.existingCategoryId() != null && c.newCategoryTitle() != null) {
            throw new IllegalArgumentException("Expected either an existing category id or a new category title");
        }

        if (c.existingCategoryId() != null) {
            return this.categoryRepository.findById(c.existingCategoryId())
                    .orElseThrow(noGameCategoryFoundException(c.existingCategoryId()));
        }

        String newCategoryTitle = c.newCategoryTitle().trim().toLowerCase();
        if (this.categoryRepository.existsByTitle(newCategoryTitle)) {
            throw new IllegalArgumentException(
                    "A category with the title '" + newCategoryTitle + "' already exists"
            );
        }

        return this.categoryRepository.save(new GameCategory(newCategoryTitle));
    }

    private Supplier<NotFoundException> noGameCategoryFoundException(UUID categoryId) {
        return () -> new NotFoundException("GameCategory", categoryId);
    }
}
