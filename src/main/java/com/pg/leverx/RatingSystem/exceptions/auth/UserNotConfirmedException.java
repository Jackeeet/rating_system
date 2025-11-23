package com.pg.leverx.RatingSystem.exceptions.auth;

import java.util.UUID;

public class UserNotConfirmedException extends RuntimeException {
    public UserNotConfirmedException(UUID userId) {
        super("User profile with id " + userId + " not confirmed.");
    }

    public UserNotConfirmedException(String message) {
        super(message);
    }
}
