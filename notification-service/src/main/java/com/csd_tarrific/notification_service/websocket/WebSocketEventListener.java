package com.csd_tarrific.notification_service.websocket;

import com.csd_tarrific.notification_service.service.RedisNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
public class WebSocketEventListener {

    @Autowired
    private RedisNotificationService redisNotificationService;

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        System.out.println("WebSocket connection established");

        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        
        // Try to get userId from session attributes first (set by interceptor)
        String userId = null;
        if (headerAccessor.getSessionAttributes() != null) {
            userId = (String) headerAccessor.getSessionAttributes().get("userId");
        }
        
        // If not in session, try to get from the connect message in the event
        if (userId == null) {
            // The connect message is stored in simpConnectMessage header
            Object connectMessage = headerAccessor.getHeader("simpConnectMessage");
            if (connectMessage instanceof org.springframework.messaging.Message) {
                StompHeaderAccessor connectAccessor = StompHeaderAccessor.wrap((org.springframework.messaging.Message<?>) connectMessage);
                userId = connectAccessor.getFirstNativeHeader("userId");
            }
        }

        if (userId != null) {
            System.out.println("User " + userId + " connected");
            redisNotificationService.setUserOnline(userId);
        } else {
            System.out.println("User ID not found");
        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        
        // Check if session attributes exist and get user ID
        if (headerAccessor.getSessionAttributes() != null) {
            String userId = (String) headerAccessor.getSessionAttributes().get("userId");
            
            if (userId != null) {
                System.out.println("User " + userId + " disconnected");
                redisNotificationService.setUserOffline(userId);
            }
        }
    }
}
