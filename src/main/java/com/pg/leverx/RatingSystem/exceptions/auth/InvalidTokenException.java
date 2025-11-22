package com.pg.leverx.RatingSystem.exceptions.auth;

public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException(String token) {
        super("Token " + token + " is invalid");
    }
}
