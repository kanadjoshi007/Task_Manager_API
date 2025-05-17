package org.task.manager.services;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class JwtTokenBlacklistService {

        private final RedisTemplate<String, String> redisTemplate;

        public JwtTokenBlacklistService(RedisTemplate<String, String> redisTemplate) {
            this.redisTemplate = redisTemplate;
        }

        public void addToBlacklist(String token, Duration ttl) {
            String key = "blacklist:" + token;
            redisTemplate.opsForValue().set(key, "revoked", ttl);
        }

        public boolean isBlacklisted(String token) {
            return Boolean.TRUE.equals(redisTemplate.hasKey("blacklist:" + token));
        }

}

