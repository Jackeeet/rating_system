package com.pg.leverx.RatingSystem.services.auth.tokens;

import org.apache.commons.lang3.RandomStringUtils;

import java.time.Duration;
import java.util.UUID;

public class PasswordResetToken extends AbstractToken {
    public PasswordResetToken(UUID userId) {
        String code = RandomStringUtils.secure().next(8, true, true);
        super(userId, code, Duration.ofMinutes(15));
    }
}
