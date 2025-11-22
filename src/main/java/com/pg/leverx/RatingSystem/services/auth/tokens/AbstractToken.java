package com.pg.leverx.RatingSystem.services.auth.tokens;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class AbstractToken {
    private final UUID id = UUID.randomUUID();
    private final String token;
    private final UUID userId;
    private final Instant expiresAt;

    protected AbstractToken(UUID userId, String token, Duration ttl) {
        this.userId = userId;
        this.token = token;
        this.expiresAt = Instant.now().plus(ttl);
    }

    public UUID getId() {
        return this.id;
    }

    public String getToken() {
        return this.token;
    }

    public UUID getUserId() {
        return this.userId;
    }

    public Instant getExpiresAt() {
        return this.expiresAt;
    }

    public boolean isExpired() {
        return this.expiresAt.isBefore(Instant.now());
    }
}
