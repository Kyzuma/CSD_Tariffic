import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";

let stompClient = null;
let emitNotification = null;

export function connectWebSocket(userId) {
  try {
    // Disconnect existing connection if any
    if (stompClient) {
      disconnectWebSocket();
    }

    // Create SockJS connection
    const socket = new SockJS("http://localhost:8081/ws");
    
    // Create STOMP client
    stompClient = new Client({
      webSocketFactory: () => socket,
      connectHeaders: {
        userId: userId,
      },
      onConnect: (_frame) => {
        // Subscribe to user-specific notifications
        stompClient.subscribe(
          `/user/${userId}/notifications`,
          (message) => {
            // Call the stored notification callback
            if (emitNotification && typeof emitNotification === "function") {
              emitNotification(message.body);
            }
          }
        );
        // Check for offline messages
        stompClient.publish({
          destination: "/app/checkMessages",
          body: userId,
        });
      },
      onStompError: (_frame) => {
        // Swallow STOMP errors silently in production
        // Don't throw, just log and continue
      },
      onWebSocketError: (_error) => {
        // Swallow WebSocket errors silently in production
        // Don't throw, just log and continue
      },
    });

    // Activate the client
    stompClient.activate();
  } catch (_error) {
    // Clean up any partial state
    stompClient = null;
  }
}

export function disconnectWebSocket() {
  if (stompClient) {
    stompClient.deactivate();
    stompClient = null;
  }
}

export function setNotificationCallback(callback) {
  emitNotification = callback;
}