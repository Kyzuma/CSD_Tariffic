package com.csd_tarrific.notification_service.websocket;

import com.csd_tarrific.notification_service.service.WebSocketNotificationService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

@Controller
public class WebSocketNotificationController {

    private final SimpMessagingTemplate messagingTemplate;
    private final WebSocketNotificationService webSocketNotificationService;

    public WebSocketNotificationController(SimpMessagingTemplate messagingTemplate, WebSocketNotificationService webSocketNotificationService) {
        this.messagingTemplate = messagingTemplate;
        this.webSocketNotificationService = webSocketNotificationService;
    }
    
    // Client → Server: Check for messages in Redis queue (also marks user as online)
    @MessageMapping("/checkMessages")  
    public void checkMessages(String userId, StompHeaderAccessor headerAccessor) {
        System.out.println("User " + userId + " checking messages");
        
        // Store userId in session for disconnect handling
        headerAccessor.getSessionAttributes().put("userId", userId);
        
        // Get and send any queued notifications
        Object result = webSocketNotificationService.getOfflineNotifications(userId);
        System.out.println("Returning: " + result);
        
        // Send the response to the user
        messagingTemplate.convertAndSendToUser(userId, "/notifications", result);
        System.out.println("Sent response to user: " + userId);
    }
}
