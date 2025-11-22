package com.pg.leverx.RatingSystem.exceptions.auth;

import java.util.UUID;

public class ExpiredTokenException extends RuntimeException {
    public ExpiredTokenException(String message) {
        super(message);
    }

    public ExpiredTokenException(UUID tokenId) {
        super("Token " + tokenId + " is expired");
    }
}
