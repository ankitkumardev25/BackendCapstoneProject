package com.scaler.backendcapstoneproject.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Turns on Spring's cache abstraction. With spring.cache.type=redis,
 * every @Cacheable / @CacheEvict is backed by Redis.
 * Cache names, TTL and key prefix are set in application.properties.
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
