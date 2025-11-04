import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

let stompClient = null;
let emitNotification = null;

export function connectWebSocket(userId) {
  try {
    console.log('[WebSocket] Connecting for user:', userId);

    // Disconnect existing connection if any
    if (stompClient) {
      disconnectWebSocket();
    }

    // Create SockJS connection
    const socket = new SockJS('http://localhost:8081/ws');
    
    // Create STOMP client
    stompClient = new Client({
      webSocketFactory: () => socket,
      connectHeaders: {
        userId: userId
      },
      onConnect: (frame) => {
        console.log('[WebSocket] Connected:', frame);
        
        // Subscribe to user-specific notifications
        stompClient.subscribe(
          `/user/${userId}/notifications`,
          (message) => {
            console.log('[WebSocket] Received notification:', message.body);
            // Call the stored notification callback
            if (emitNotification && typeof emitNotification === 'function') {
              emitNotification(message.body);
            }
          }
        );

        console.log('[WebSocket] Subscribed to notifications for user:', userId);
        
        // Check for offline messages
        stompClient.publish({
          destination: '/app/checkMessages',
          body: userId
        });
      },
      onStompError: (frame) => {
        console.error('[WebSocket] STOMP error:', frame);
        // Don't throw, just log and continue
      },
      onWebSocketError: (error) => {
        console.error('[WebSocket] WebSocket error:', error);
        // Don't throw, just log and continue
      }
    });

    // Activate the client
    stompClient.activate();
  } catch (error) {
    console.warn('[WebSocket] Failed to connect WebSocket, continuing without notifications:', error.message);
    // Clean up any partial state
    stompClient = null;
  }
}

export function disconnectWebSocket() {
  if (stompClient) {
    console.log('[WebSocket] Disconnecting...');
    stompClient.deactivate();
    stompClient = null;
  }
}

export function setNotificationCallback(callback) {
  emitNotification = callback;
}