package com.example.core.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@ConfigurationProperties(prefix = "app.cache")
public class ApplicationCacheProperties {

    private final List<String> cacheNames = new ArrayList<>();

    @Data
    public static class CacheProperties {
        private Duration expiry = Duration.ZERO;
    }

    // Внутренняя карта для хранения TTL по каждому кэшу (добавим ниже)
    private final Map<String, CacheProperties> caches = new HashMap<>();
}