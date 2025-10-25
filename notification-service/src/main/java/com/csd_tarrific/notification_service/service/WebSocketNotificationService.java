package com.csd_tarrific.notification_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final RedisNotificationService redisNotificationService;

    @Autowired
    public WebSocketNotificationService(SimpMessagingTemplate messagingTemplate, 
                             RedisNotificationService redisNotificationService) {
        this.messagingTemplate = messagingTemplate;
        this.redisNotificationService = redisNotificationService;
    }

    public String processNotification(String userId, String message) {
        // Add any business logic here (e.g., validation, formatting, logging)
        return "Processed notification for user " + userId + ": " + message;
    }

    // Send notification to user (called from SQS handlers, other services, etc.)
    public void sendNotificationToUser(String userId, String message) {
        // Process the notification through business logic
        String processedMessage = processNotification(userId, message);
        
        // Check if user is online
        if (redisNotificationService.isUserOnline(userId)) {
            // User is online, send via WebSocket
            messagingTemplate.convertAndSendToUser(userId, "/notifications", processedMessage);
            System.out.println("Sent real-time notification to online user: " + userId);
        } else {
            // User is offline, store in Redis
            redisNotificationService.storeOfflineNotification(userId, processedMessage);
            System.out.println("Stored offline notification for user: " + userId);
        }
    }

    // Get offline notifications from Redis (called by client)
    public Object getOfflineNotifications(String userId) {
        // Mark user as online
        redisNotificationService.setUserOnline(userId);

        List<Object> notifications = redisNotificationService.getOfflineNotifications(userId);
        
        if (notifications == null || notifications.isEmpty()) {
            return "No offline notifications for user: " + userId;
        }
        
        // Clear the notifications after retrieving them
        redisNotificationService.clearOfflineNotifications(userId);
        
        return notifications;
    }

    // Mark user as offline (call this when user disconnects)
    public void markUserOffline(String userId) {
        redisNotificationService.setUserOffline(userId);
    }
}