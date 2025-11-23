package com.pg.leverx.RatingSystem.exceptions.email;

public class EmailSendException extends RuntimeException {
    public EmailSendException(String message) {
        super(message);
    }
}
