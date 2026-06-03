package com.verificacion.api_ciudadana.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CacheConfig {

    // Esto crea explícitamente el Bean de almacenamiento en caché interno que Spring Boot 4 te está solicitando
    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("puntosLicencia");
    }
}