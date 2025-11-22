package com.pg.leverx.RatingSystem.validation;

import com.pg.leverx.RatingSystem.dtos.game.GameRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class GameRefValidator implements ConstraintValidator<ValidGameRef, GameRequest> {
    @Override
    public boolean isValid(GameRequest gameRequest, ConstraintValidatorContext constraintValidatorContext) {
        if (gameRequest == null) {
            return false;
        }

        boolean hasExistingGame = gameRequest.existingGameId() != null;

        boolean hasNewTitle = gameRequest.newTitle() != null && !gameRequest.newTitle().isBlank();
        boolean hasNewDescription = gameRequest.newDescription() != null && !gameRequest.newDescription().isBlank();
        boolean hasNewCategories = gameRequest.newGameCategories() != null;

        return hasExistingGame ^ (hasNewTitle && hasNewDescription && hasNewCategories);
    }
}
