package com.jumbotail.shipping.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Cache configuration using Caffeine for fast, in-memory caching.
 * <p>
 * Two caches are configured:
 * <ul>
 * <li><b>nearestWarehouse</b>: caches nearest-warehouse lookups (TTL: 5
 * minutes, max 100 entries)</li>
 * <li><b>shippingCharge</b>: caches shipping charge results (TTL: 5 minutes,
 * max 500 entries)</li>
 * </ul>
 * Caching avoids redundant distance calculations and database queries for
 * repeated requests.
 */
@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                "nearestWarehouse", "shippingCharge");

        cacheManager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .maximumSize(500)
                .recordStats());

        return cacheManager;
    }
}
