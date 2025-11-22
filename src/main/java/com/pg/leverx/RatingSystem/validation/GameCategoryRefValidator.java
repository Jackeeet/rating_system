package com.pg.leverx.RatingSystem.validation;

import com.pg.leverx.RatingSystem.dtos.game.GameCategoryRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class GameCategoryRefValidator implements ConstraintValidator<ValidGameCategoryRef, GameCategoryRequest> {
    @Override
    public boolean isValid(GameCategoryRequest gameCategoryRequest, ConstraintValidatorContext constraintValidatorContext) {
        if (gameCategoryRequest == null) {
            return false;
        }

        boolean hasExistingCategory = gameCategoryRequest.existingCategoryId() != null;
        boolean hasNewCategoryTitle = gameCategoryRequest.newCategoryTitle() != null &&
                !gameCategoryRequest.newCategoryTitle().isBlank();

        return hasExistingCategory ^ hasNewCategoryTitle;
    }
}
