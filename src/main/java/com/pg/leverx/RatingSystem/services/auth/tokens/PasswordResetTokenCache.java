package com.pg.leverx.RatingSystem.services.auth.tokens;

import java.util.Optional;

public interface PasswordResetTokenCache {
    void saveToken(PasswordResetToken token);

    Optional<PasswordResetToken> getToken(String token);

    void deleteToken(String token);
}
