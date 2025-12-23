package com.log4rich.test.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Cache configuration to test cache operations logging.
 */
@Configuration
public class CacheConfig {

    private static final Logger logger = LogManager.getLogger(CacheConfig.class);

    @Bean
    public CacheManager cacheManager() {
        logger.info("Configuring Caffeine cache manager");

        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .initialCapacity(100)
                .maximumSize(500)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .recordStats());

        logger.info("Cache configuration: initialCapacity=100, maxSize=500, expireAfterWrite=10min");
        return cacheManager;
    }
}
