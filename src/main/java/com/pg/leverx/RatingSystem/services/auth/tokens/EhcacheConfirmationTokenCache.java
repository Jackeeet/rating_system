package com.pg.leverx.RatingSystem.services.auth.tokens;

import org.ehcache.Cache;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class EhcacheConfirmationTokenCache implements ConfirmationTokenCache {
    private final Cache<String, ConfirmationToken> cache;

    public EhcacheConfirmationTokenCache(Cache<String, ConfirmationToken> cache) {
        this.cache = cache;
    }

    @Override
    public void saveToken(ConfirmationToken token) {
        cache.put(token.getToken(), token);
    }

    @Override
    public Optional<ConfirmationToken> getToken(String token) {
        return Optional.ofNullable(cache.get(token));
    }

    @Override
    public void deleteToken(String token) {
        cache.remove(token);
    }
}
