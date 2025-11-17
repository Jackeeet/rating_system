package com.pg.leverx.RatingSystem.exceptions;

import java.util.UUID;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String entityName, UUID id) {
        super(entityName + " with id " + id + " not found");
    }
}
