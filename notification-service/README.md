# Notification Service

A Spring Boot microservice for handling real-time notifications with WebSocket, SQS, and Redis integration.

## Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Main Backend  │    │   Inbound SQS   │    │  Notification   │
│   (Cron Jobs)   │───►│   (Queue)       │───►│   Service       │
│                 │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                                       │
                                                       ▼
                                               ┌─────────────────┐
                                               │   User Online?  │
                                               │   (Redis Check) │
                                               └─────────────────┘
                                                       │
                                    ┌─────────────────┴─────────────────┐
                                    ▼                                   ▼
                           ┌─────────────────┐                ┌─────────────────┐
                           │   WebSocket     │                │   Redis Queue   │
                           │   (Real-time)   │                │   (Offline)     │
                           └─────────────────┘                └─────────────────┘
                                    │                                   │
                                    ▼                                   ▼
                           ┌─────────────────┐                ┌─────────────────┐
                           │   Frontend      │                │   Next Login:   │
                           │   (Online)      │                │   Send Queued   │
                           └─────────────────┘                │   Notifications │
                                                              └─────────────────┘
```

## Features

- **Real-time Notifications**: WebSocket-based delivery for online users
- **Reliable Queuing**: Redis-based queuing for offline users
- **SQS Integration**: AWS SQS for message processing and DLQ handling
- **Session Management**: Redis-based user session tracking
- **Fault Tolerance**: DLQ fallback for failed deliveries

## Folder Structure

```
src/main/java/com/csd_tarrific/notification_service/
├── NotificationServiceApplication.java
├── config/
│   ├── WebSocketConfig.java        # WebSocket configuration
│   ├── SqsConfig.java              # AWS SQS configuration
│   └── RedisConfig.java            # Redis configuration
├── controller/
│   └── WebSocketController.java    # WebSocket connection handling
├── model/
│   ├── Notification.java           # Notification entity
│   └── UserSession.java            # User session model
├── service/
│   ├── NotificationService.java    # Core notification logic
│   ├── SqsMessageListener.java     # SQS message processing
│   ├── SqsDlqProcessor.java        # DLQ message handling
│   ├── WebSocketSessionManager.java# Session management
│   └── RedisService.java           # Redis operations
├── dto/
│   ├── NotificationMessage.java    # Notification DTO
│   ├── ConnectMessage.java         # Connection DTO
│   └── NotificationResponse.java   # Response DTO
└── security/
    └── (Future: WebSocket security)
```

## Configuration

### Environment Variables

```bash
# AWS Configuration
AWS_ACCESS_KEY=your-access-key
AWS_SECRET_KEY=your-secret-key
AWS_REGION=us-east-1

# SQS Queue URLs
SQS_INBOUND_QUEUE_URL=https://sqs.us-east-1.amazonaws.com/account/notification-inbound-queue
SQS_DLQ_URL=https://sqs.us-east-1.amazonaws.com/account/notification-dlq

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=
```

### Application Properties

See `src/main/resources/application.yml` for detailed configuration.

## Usage

### Starting the Service

```bash
mvn spring-boot:run
```

### WebSocket Connection

```javascript
const socket = new WebSocket('ws://localhost:8081/notifications');

socket.onopen = function() {
    // Send user authentication
    socket.send(JSON.stringify({
        userId: 'user123',
        type: 'CONNECT'
    }));
};

socket.onmessage = function(event) {
    const notification = JSON.parse(event.data);
    console.log('Received notification:', notification);
};
```

### Sending Notifications

The main backend should send notifications to the SQS queue:

```json
{
  "id": "notif-123",
  "userId": "user123",
  "message": "Your tariff calculation is complete",
  "type": "CALCULATION_COMPLETE",
  "data": {
    "tariffId": 456,
    "rate": "5.5%"
  }
}
```

## Dependencies

- Spring Boot 3.5.7
- Spring WebSocket
- Spring Data Redis
- AWS SQS SDK
- Lombok
- Java 21

## Development

### Prerequisites

- Java 21
- Maven 3.6+
- Redis server
- AWS SQS queues

### Running Locally

1. Start Redis server
2. Configure AWS credentials
3. Create SQS queues
4. Run the application

```bash
mvn spring-boot:run
```

## API Endpoints

- **WebSocket**: `ws://localhost:8081/notifications`
- **Health Check**: `GET /actuator/health` (if actuator is enabled)

## Message Flow

1. **Main Backend** sends notification to SQS
2. **Notification Service** processes message
3. **Check User Status** in Redis
4. **If Online**: Send via WebSocket
5. **If Offline**: Queue in Redis
6. **Next Login**: Send queued notifications via WebSocket
