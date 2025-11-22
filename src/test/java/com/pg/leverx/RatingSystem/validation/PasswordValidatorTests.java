package com.pg.leverx.RatingSystem.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PasswordValidatorTests {
    private PasswordValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PasswordValidator();
    }

    @Test
    void isValid_whenNullPassword_returnsFalse() {
        assertFalse(validator.isValid(null, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "\n"})
    void isValid_whenBlankPassword_returnsFalse(String password) {
        assertFalse(validator.isValid(password, null));
    }

    @Test
    void isValid_whenNoDigits_returnsFalse() {
        assertFalse(validator.isValid("AbCdEfGh", null));
    }

    @Test
    void isValid_whenNoUpperCaseChars_returnsFalse() {
        assertFalse(validator.isValid("1bcdefg8", null));
    }

    @Test
    void isValid_whenNoLowerCaseChars_returnsFalse() {
        assertFalse(validator.isValid("1BCDEFG8", null));
    }

    @Test
    void isValid_whenPasswordTooShort_returnsFalse() {
        assertFalse(validator.isValid("1bC!", null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "He11o world!", " He11oworld!", "He11oworld! ", "He11o\nworld", "He11o\tworld"
    })
    void isValid_whenContainsWhitespace_returnsFalse(String password) {
        assertFalse(validator.isValid(password, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"GoodPa55Word", "0k!PasswdContainsZero", "asdfGHJK1234"})
    void isValid_whenAllConditionsFulfilled_returnsTrue(String password) {
        assertTrue(validator.isValid(password, null));
    }
}