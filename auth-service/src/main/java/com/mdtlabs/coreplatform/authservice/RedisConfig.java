package com.mdtlabs.coreplatform.authservice;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

import redis.clients.jedis.JedisPoolConfig;


/**
 * <p>
 * Redis configuration on user token.
 * </p>
 *
 * @author Prabu Created on 04 Jan 2023
 *
 */
@Configuration
@EnableRedisRepositories
public class RedisConfig {

    @Value("${spring.redis.host}")
    private String redisHost;

    @Value("${spring.redis.port}")
    private int redisPort;
    
//    @Value("${spring.redis.password}")
//    private String redisPassword;

    /**
     * <p>
     * Connection factory bean to register jedis connection factory.
     * </p>
     *
     * @return JedisConnectionFactory - bean
     */
    @Bean
    public JedisConnectionFactory connectionFactory() {
        RedisStandaloneConfiguration redisStandaloneconfiguration = new RedisStandaloneConfiguration();
        redisStandaloneconfiguration.setHostName(redisHost);
        redisStandaloneconfiguration.setPort(redisPort);
//        redisStandaloneconfiguration.setPassword(redisPassword);
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxIdle(Constants.ONE);
        poolConfig.setBlockWhenExhausted(Constants.BOOLEAN_TRUE);
        JedisClientConfiguration.JedisPoolingClientConfigurationBuilder jedisConfig = 
            (JedisClientConfiguration.JedisPoolingClientConfigurationBuilder) JedisClientConfiguration.builder();
        jedisConfig.poolConfig(poolConfig);
        JedisClientConfiguration jedisClientConfig = jedisConfig.build();
        return new JedisConnectionFactory(redisStandaloneconfiguration, jedisClientConfig);
    }
    
    /**
     * <p>
     * Redis cache manager builder customizer bean is to register builder.
     * </p>
     *
     * @return RedisCacheManagerBuilderCustomizer - bean
     */
    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
        return builder -> builder.withCacheConfiguration(Constants.TOKENS,
                RedisCacheConfiguration.defaultCacheConfig());
    }

    /**
     * <p>
     * Cache configuration bean is to register redis cache configuration.
     * </p>
     *
     * @return RedisCacheConfiguration - bean
     */
    @Bean
    public RedisCacheConfiguration cacheConfiguration() {
        return RedisCacheConfiguration.defaultCacheConfig().disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()));
    }
    
    /**
     * <p>
     * Redis template bean is to register redis template.
     * </p>
     *
     * @return RedisTemplate - bean
     */
    @Bean
    RedisTemplate<String, Map<String, List<String>>> redisTemplate() {
        final RedisTemplate<String, Map<String, List<String>>> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory());
        template.afterPropertiesSet();
        return template;
    }
    
}
