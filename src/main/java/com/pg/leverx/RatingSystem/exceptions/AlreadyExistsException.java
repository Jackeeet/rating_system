package com.pg.leverx.RatingSystem.exceptions;

public class AlreadyExistsException extends RuntimeException {
    public AlreadyExistsException(String message) {
        super(message);
    }

    public AlreadyExistsException(String entityName, String uniqueFieldName, String uniqueFieldValue) {
        super(entityName + " with " + uniqueFieldName + " " + uniqueFieldValue + " already exists");
    }
}
