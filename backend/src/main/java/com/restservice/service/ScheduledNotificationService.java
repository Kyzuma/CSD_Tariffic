package com.restservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;
import java.util.List;
import com.restservice.model.Tariff;
import com.restservice.repository.TariffRepository;

@Slf4j
@Service
public class ScheduledNotificationService {

    private final SqsClient sqsClient;
    
    @Value("${aws.sqs.queue.url}")
    private String queueUrl;

    @Autowired
    public ScheduledNotificationService(AwsCredentialsProvider credentialsProvider, 
                                       @Value("${VITE_COGNITO_REGION}") String region) {
        this.sqsClient = SqsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(credentialsProvider)
                .build();
    }

    @Scheduled(cron = "0 0 0 * * *") // Run at midnight every day
    public void sendScheduledNotification() {
        try {
            LocalDateTime today = LocalDateTime.now();
            // Find all new tarrifs with today's date
            System.out.println("Finding new tariffs for today: " + today);

            // Message body will be a JSON object with the following fields:
            // Build JSON string for the message body exactly as required
            String messageBody = """
            {
              "tariffId": "940310",
              "hsCode": "940310",
              "startDate": "2025-10-14",
              "rate": "25.00%",
              "origin": "CN",
              "destination": "US",
              "description": "Additional tariff on kitchen cabinets and upholstered furniture",
              "subscribers": [
                "user-123",
                "user-456"
              ]
            }
            """;

            // SendMessageRequest request = SendMessageRequest.builder()
            //         .queueUrl(queueUrl)
            //         .messageBody(messageBody)
            //         .build();

            // sqsClient.sendMessage(request);

        } catch (Exception e) {
            System.err.println("Error sending scheduled notification: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
