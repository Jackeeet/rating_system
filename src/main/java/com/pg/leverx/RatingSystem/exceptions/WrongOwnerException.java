package com.pg.leverx.RatingSystem.exceptions;

import java.util.UUID;

public class WrongOwnerException extends RuntimeException {
    public WrongOwnerException(String message) {
        super(message);
    }

    public WrongOwnerException(String entityName, UUID entityId, UUID userId) {
        super(entityName + " with id " + entityId + " does not belong to user with id " + userId);
    }
}
