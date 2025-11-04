package com.csd_tarrific.notification_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class RedisNotificationService {
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String OFFLINE_NOTIFICATIONS_KEY = "offline_notifications:";
    private static final String USER_TARIFF_SUBSCRIPTIONS_KEY = "user:tariffs:";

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
        
        // Get current count of messages for this user
        Long messageCount = redisTemplate.opsForList().size(key);
        System.out.println("REDIS: Stored offline notification for user: " + userId + 
                          " (Total messages: " + messageCount + "), message: " + message);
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

    /**
     * Get the count of pending offline notifications for a user
     */
    public long getOfflineNotificationCount(String userId) {
        String key = OFFLINE_NOTIFICATIONS_KEY + userId;
        Long count = redisTemplate.opsForList().size(key);
        return count != null ? count : 0;
    }

    /**
     * Subscribe a user to a tariff (using Redis Set)
     */
    public void subscribeToTariff(String userId, String tariffId) {
        String key = USER_TARIFF_SUBSCRIPTIONS_KEY + userId;
        redisTemplate.opsForSet().add(key, tariffId);
        System.out.println("User " + userId + " subscribed to tariff: " + tariffId);
    }

    /**
     * Unsubscribe a user from a tariff
     */
    public void unsubscribeFromTariff(String userId, String tariffId) {
        String key = USER_TARIFF_SUBSCRIPTIONS_KEY + userId;
        redisTemplate.opsForSet().remove(key, tariffId);
        System.out.println("User " + userId + " unsubscribed from tariff: " + tariffId);
    }

    /**
     * Check if a user is subscribed to a specific tariff
     */
    public boolean isSubscribedToTariff(String userId, String tariffId) {
        String key = USER_TARIFF_SUBSCRIPTIONS_KEY + userId;
        Boolean isMember = redisTemplate.opsForSet().isMember(key, tariffId);
        return isMember != null && isMember;
    }

    /**
     * Get all tariffs a user is subscribed to
     */
    public Set<Object> getUserTariffSubscriptions(String userId) {
        String key = USER_TARIFF_SUBSCRIPTIONS_KEY + userId;
        Set<Object> subscriptions = redisTemplate.opsForSet().members(key);
        System.out.println("User " + userId + " has " + (subscriptions != null ? subscriptions.size() : 0) + " tariff subscriptions");
        return subscriptions;
    }

    /**
     * Get count of tariff subscriptions for a user
     */
    public long getUserTariffSubscriptionCount(String userId) {
        String key = USER_TARIFF_SUBSCRIPTIONS_KEY + userId;
        Long count = redisTemplate.opsForSet().size(key);
        return count != null ? count : 0;
    }

    /**
     * Remove all tariff subscriptions for a user
     */
    public void clearUserTariffSubscriptions(String userId) {
        String key = USER_TARIFF_SUBSCRIPTIONS_KEY + userId;
        redisTemplate.delete(key);
        System.out.println("Cleared all tariff subscriptions for user: " + userId);
    }
}
