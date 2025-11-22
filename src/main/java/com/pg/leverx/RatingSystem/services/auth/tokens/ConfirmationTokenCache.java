package com.pg.leverx.RatingSystem.services.auth.tokens;

import java.util.Optional;

public interface ConfirmationTokenCache {
    void saveToken(ConfirmationToken token);

    Optional<ConfirmationToken> getToken(String token);

    void deleteToken(String token);
}
