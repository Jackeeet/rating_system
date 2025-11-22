package com.pg.leverx.RatingSystem.exceptions;

import com.pg.leverx.RatingSystem.models.user.UserRole;

public class WrongRoleException extends RuntimeException {
    public WrongRoleException(UserRole expectedRole) {
        super("User must be " + expectedRole.name());
    }

    public WrongRoleException(String message) {
        super(message);
    }
}
