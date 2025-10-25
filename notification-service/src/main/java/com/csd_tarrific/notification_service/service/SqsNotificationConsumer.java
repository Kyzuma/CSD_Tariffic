package com.csd_tarrific.notification_service.service;

import com.csd_tarrific.notification_service.dto.TariffNotificationMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SqsNotificationConsumer {

    private final SqsClient sqsClient;
    private final WebSocketNotificationService webSocketNotificationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${aws.sqs.queue-url}")
    private String queueUrl;

    @Scheduled(fixedRate = 5000)
    public void poll() {
        try {
            List<Message> messages = sqsClient.receiveMessage(
                ReceiveMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .maxNumberOfMessages(10)
                    .waitTimeSeconds(10)
                    .build()
            ).messages();

            for (Message msg : messages) {
                System.out.println("Received SQS message: " + msg.body());
                
                // Process the message through your notification service
                processMessage(msg.body());
                
                // Delete the message after processing
                sqsClient.deleteMessage(DeleteMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .receiptHandle(msg.receiptHandle())
                        .build());
            }
        } catch (Exception e) {
            System.err.println("Error processing SQS messages: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void processMessage(String messageBody) {
        try {
            // Parse JSON message
            TariffNotificationMessage notification = objectMapper.readValue(messageBody, TariffNotificationMessage.class);
            
            // Send notification to all subscribers using the TariffNotificationMessage object
            for (String userId : notification.getSubscribers()) {
                webSocketNotificationService.sendNotificationToUser(userId, notification);
            }
            
        } catch (Exception e) {
            System.err.println("Error processing JSON message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
