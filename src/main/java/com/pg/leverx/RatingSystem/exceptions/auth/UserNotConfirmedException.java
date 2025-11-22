package com.pg.leverx.RatingSystem.exceptions.auth;

public class UserNotConfirmedException extends RuntimeException {
    public UserNotConfirmedException() {
        super("User profile not yet confirmed. Please check the email provided at registration for a confirmation link");
    }

    public UserNotConfirmedException(String message) {
        super(message);
    }
}
