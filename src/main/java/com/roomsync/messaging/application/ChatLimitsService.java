package com.roomsync.messaging.application;

import com.roomsync.subscription.SubscriptionApi;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatLimitsService {

    private final RedisTemplate<String, String> redisTemplate;
    private final SubscriptionApi subscriptionApi;

    public boolean canInitiateChat(String userId) {
        if (subscriptionApi.hasActivePremiumPlan(userId)) {
            return true;
        }

        String key = "free_chats:" + userId;
        String countStr = redisTemplate.opsForValue().get(key);
        int count = countStr != null ? Integer.parseInt(countStr) : 0;

        return count < 5;
    }

    public void incrementChatCount(String userId) {
        if (subscriptionApi.hasActivePremiumPlan(userId)) {
            return;
        }

        String key = "free_chats:" + userId;
        redisTemplate.opsForValue().increment(key);
    }
}
