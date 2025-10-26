package com.csd_tarrific.notification_service.service;

import com.csd_tarrific.notification_service.dto.TariffNotificationMessage;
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

    // Send notification to user using TariffNotificationMessage object
    // This service will determine if user is online or offline and send the notification accordingly
    public void sendNotificationToUser(String userId, TariffNotificationMessage tariffNotification) {
        // Format the notification message
        String message = String.format(
            "New Tariff Alert: %s from %s to %s - Rate: %s (Effective: %s)",
            tariffNotification.getDescription(),
            tariffNotification.getOrigin(),
            tariffNotification.getDestination(),
            tariffNotification.getRate(),
            tariffNotification.getStartDate()
        );
        
        // Process the notification through business logic
        String processedMessage = processNotification(userId, message);
        
        // Check if user is online
        if (redisNotificationService.isUserOnline(userId)) {
            // User is online, send via WebSocket
            messagingTemplate.convertAndSendToUser(userId, "/notifications", processedMessage);
        } else {
            // User is offline, store in Redis
            redisNotificationService.storeOfflineNotification(userId, processedMessage);
        }
    }

    // Get offline notifications from Redis (called by client)
    public List<Object> getOfflineNotifications(String userId) {
        List<Object> notifications = redisNotificationService.getOfflineNotifications(userId);
        
        if (notifications == null || notifications.isEmpty()) {
            return List.of(); // Return empty list instead of string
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