package com.br.techcommerce.orderservice.repository;

import com.br.techcommerce.orderservice.port.out.CartRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Repository
public class RedisCartRepository implements CartRepository {
    private static final String KEY_PREFIX = "cart:";
    private static final Duration CART_TTL = Duration.ofDays(7);

    private final StringRedisTemplate redisTemplate;

    public RedisCartRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Map<UUID, Integer> findItems(UUID userId) {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key(userId));
        Map<UUID, Integer> items = new HashMap<>();
        entries.forEach((productId, quantity) ->
                items.put(UUID.fromString(productId.toString()), Integer.parseInt(quantity.toString())));
        return items;
    }

    @Override
    public void saveItem(UUID userId, UUID productId, int quantity) {
        String key = key(userId);
        redisTemplate.opsForHash().put(key, productId.toString(), Integer.toString(quantity));
        redisTemplate.expire(key, CART_TTL);
    }

    @Override
    public void removeItem(UUID userId, UUID productId) {
        String key = key(userId);
        redisTemplate.opsForHash().delete(key, productId.toString());
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            redisTemplate.expire(key, CART_TTL);
        }
    }

    @Override
    public void clear(UUID userId) {
        redisTemplate.delete(key(userId));
    }

    private String key(UUID userId) {
        return KEY_PREFIX + userId;
    }
}
