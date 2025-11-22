package com.pg.leverx.RatingSystem.config;

import com.pg.leverx.RatingSystem.services.auth.tokens.ConfirmationToken;
import com.pg.leverx.RatingSystem.services.auth.tokens.PasswordResetToken;
import org.ehcache.Cache;
import org.ehcache.CacheManager;
import org.ehcache.config.builders.CacheConfigurationBuilder;
import org.ehcache.config.builders.CacheManagerBuilder;
import org.ehcache.config.builders.ExpiryPolicyBuilder;
import org.ehcache.config.builders.ResourcePoolsBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class TestCacheConfig {
    @Bean
    public CacheManager cacheManager() {
        return CacheManagerBuilder.newCacheManagerBuilder()
                .withCache("confirmationTokenCache", CacheConfigurationBuilder.newCacheConfigurationBuilder(
                                String.class, ConfirmationToken.class,
                                ResourcePoolsBuilder.heap(10)
                        ).withExpiry(ExpiryPolicyBuilder.timeToLiveExpiration(Duration.ofMinutes(5))).build()
                ).withCache("passwordResetTokenCache", CacheConfigurationBuilder.newCacheConfigurationBuilder(
                                String.class, PasswordResetToken.class,
                                ResourcePoolsBuilder.heap(10)
                        ).withExpiry(ExpiryPolicyBuilder.timeToLiveExpiration(Duration.ofMinutes(5))).build()
                ).build(true);
    }

    @Bean
    public Cache<String, ConfirmationToken> confirmationTokenCache(CacheManager cacheManager) {
        return cacheManager.getCache("confirmationTokenCache", String.class, ConfirmationToken.class);
    }

    @Bean
    public Cache<String, PasswordResetToken> passwordResetTokenCache(CacheManager cacheManager) {
        return cacheManager.getCache("passwordResetTokenCache", String.class, PasswordResetToken.class);
    }
}
