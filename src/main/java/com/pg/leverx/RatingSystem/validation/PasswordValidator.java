package com.pg.leverx.RatingSystem.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {
    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null || s.isBlank()) {
            return false;
        }

        boolean hasMinLength = s.length() >= 8;
        boolean hasWhiteSpace = s.chars().anyMatch(Character::isWhitespace);
        boolean hasDigits = s.chars().anyMatch(Character::isDigit);
        boolean hasUppercase = s.chars().anyMatch(Character::isUpperCase);
        boolean hasLowercase = s.chars().anyMatch(Character::isLowerCase);

        return hasMinLength && hasDigits && hasUppercase && hasLowercase
                && !hasWhiteSpace;
    }
}
