package com.pg.leverx.RatingSystem.services.auth.tokens;

import java.time.Duration;
import java.util.UUID;

public class ConfirmationToken extends AbstractToken {
    public ConfirmationToken(UUID userId) {
        super(userId, UUID.randomUUID().toString(), Duration.ofHours(24));
    }
}
