package com.example.poc.config;

import com.example.poc.product.ProductDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    public static final String PRODUCTS = "products";

    @Bean
    RedisCacheManagerBuilderCustomizer productCache(ObjectMapper mapper,
                                                    @Value("${poc.cache-ttl}") Duration ttl) {
        var serializer = new Jackson2JsonRedisSerializer<>(mapper, ProductDto.class);
        var config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(serializer));
        // transactionAware: cache silme işlemi DB commit'inden sonra yapılır.
        return builder -> builder.withCacheConfiguration(PRODUCTS, config).transactionAware();
    }

    /** Redis erişilemezse hata loglanır, istek veritabanından karşılanır. */
    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }
}
