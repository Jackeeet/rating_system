package com.pg.leverx.RatingSystem.exceptions;

import java.util.UUID;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String entityName, UUID id) {
        super(entityName + " with id " + id + " not found");
    }

    public NotFoundException(String entityName, String uniqueFieldName, String uniqueFieldValue) {
        super(entityName + " with " + uniqueFieldName + " " + uniqueFieldValue + " not found");
    }
}
