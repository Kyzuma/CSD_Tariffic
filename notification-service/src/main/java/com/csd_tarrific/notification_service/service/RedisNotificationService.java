package com.csd_tarrific.notification_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class RedisNotificationService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String OFFLINE_NOTIFICATIONS_KEY = "offline_notifications:";
    private static final long NOTIFICATION_TTL_HOURS = 24; // Notifications expire after 24 hours

    @Autowired
    public RedisNotificationService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Store a notification for an offline user
     */
    public void storeOfflineNotification(String userId, String message) {
        String key = OFFLINE_NOTIFICATIONS_KEY + userId;
        redisTemplate.opsForList().rightPush(key, message);
        redisTemplate.expire(key, NOTIFICATION_TTL_HOURS, TimeUnit.HOURS);
        System.out.println("Stored offline notification for user: " + userId + ", message: " + message);
    }

    /**
     * Get all offline notifications for a user
     */
    public List<Object> getOfflineNotifications(String userId) {
        String key = OFFLINE_NOTIFICATIONS_KEY + userId;
        List<Object> notifications = redisTemplate.opsForList().range(key, 0, -1);
        System.out.println("Retrieved " + (notifications != null ? notifications.size() : 0) + " offline notifications for user: " + userId);
        return notifications;
    }

    /**
     * Clear all offline notifications for a user (after they've been delivered)
     */
    public void clearOfflineNotifications(String userId) {
        String key = OFFLINE_NOTIFICATIONS_KEY + userId;
        redisTemplate.delete(key);
        System.out.println("Cleared offline notifications for user: " + userId);
    }

    /**
     * Mark a user as online
     */
    public void setUserOnline(String userId) {
        redisTemplate.opsForValue().set(userId, "true"); 
        System.out.println("User " + userId + " marked as online");
    }

    /**
     * Mark a user as offline
     */
    public void setUserOffline(String userId) {
        redisTemplate.delete(userId);
        System.out.println("User " + userId + " marked as offline");
    }

    /**
     * Check if a user is online
     */
    public boolean isUserOnline(String userId) {
        Boolean exists = redisTemplate.hasKey(userId);
        boolean isOnline = exists != null && exists;
        System.out.println("User " + userId + " is " + (isOnline ? "online" : "offline"));
        return isOnline;
    }
}
