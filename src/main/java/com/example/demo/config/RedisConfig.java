package com.example.demo.config;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
public class RedisConfig {

    @Value("${spring.redis.nodes}")
    private String redisNodes;

    @Bean
    public List<RedisClient> redisClients() {
        String[] nodeList = redisNodes.split(",");
        return Arrays.stream(nodeList)
                .map(node -> {
                    String[] hostPort = node.split(":");
                    RedisURI redisURI = RedisURI.builder()
                            .withHost(hostPort[0])
                            .withPort(Integer.parseInt(hostPort[1]))
                            .withTimeout(Duration.ofSeconds(3))
                            .build();
                    return RedisClient.create(redisURI);
                })
                .collect(Collectors.toList());
    }

    @Bean
    public List<StatefulRedisConnection<String, String>> redisConnections(List<RedisClient> redisClientList) {
        return redisClientList.stream()
                .map(RedisClient::connect)
                .collect(Collectors.toList());
    }
}
