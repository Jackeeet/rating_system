package com.pg.leverx.RatingSystem.services.auth.tokens;

import org.ehcache.Cache;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class EhcachePasswordResetTokenCache implements PasswordResetTokenCache {
    private final Cache<String, PasswordResetToken> cache;

    public EhcachePasswordResetTokenCache(Cache<String, PasswordResetToken> cache) {
        this.cache = cache;
    }

    @Override
    public void saveToken(PasswordResetToken token) {
        cache.put(token.getToken(), token);
    }

    @Override
    public Optional<PasswordResetToken> getToken(String token) {
        return Optional.ofNullable(cache.get(token));
    }

    @Override
    public void deleteToken(String token) {
        cache.remove(token);
    }
}
