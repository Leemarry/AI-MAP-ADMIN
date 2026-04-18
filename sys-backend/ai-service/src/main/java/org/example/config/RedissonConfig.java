package org.example.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.codec.JsonJacksonCodec;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class RedissonConfig {

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    @Value("${spring.data.redis.password:}")
    private String redisPassword;

    @Value("${spring.data.redis.database:7}")
    private int redisDatabase;

    @Value("${spring.chat-redis.host:localhost}")
    private String chatRedisHost;

    @Value("${spring.chat-redis.port:6379}")
    private int chatRedisPort;

    @Value("${spring.chat-redis.password:}")
    private String chatRedisPassword;

    @Value("${spring.chat-redis.database:10}")
    private int chatRedisDatabase;

    @Primary
    @Bean(name = "redissonClient")
    public RedissonClient redissonClient() {
        Config config = new Config();
        
        config.setCodec(new JsonJacksonCodec());
        
        String address = "redis://" + redisHost + ":" + redisPort;
        config.useSingleServer()
                .setAddress(address)
                .setDatabase(redisDatabase);

        if (redisPassword != null && !redisPassword.isEmpty()) {
            config.useSingleServer().setPassword(redisPassword);
        }

        return Redisson.create(config);
    }

    @Bean(name = "chatRedissonClient")
    public RedissonClient chatRedissonClient() {
        Config config = new Config();
        
        config.setCodec(new JsonJacksonCodec());
        
        String address = "redis://" + chatRedisHost + ":" + chatRedisPort;
        config.useSingleServer()
                .setAddress(address)
                .setDatabase(chatRedisDatabase);

        if (chatRedisPassword != null && !chatRedisPassword.isEmpty()) {
            config.useSingleServer().setPassword(chatRedisPassword);
        }

        return Redisson.create(config);
    }
}
