package com.restservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restservice.dto.TariffNotificationMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import com.restservice.model.Tariff;

@Slf4j
@Service
@Profile("!test")
public class ScheduledNotificationService {

    private final SqsClient sqsClient;
    private final TariffService tariffService;
    private final UserTariffsSubscriptionsService userTariffsSubscriptionsService;
    private final ObjectMapper objectMapper;

    @Value("${aws.sqs.queue.url}")
    private String queueUrl;

    @Autowired
    public ScheduledNotificationService(AwsCredentialsProvider credentialsProvider,
            @Value("${aws.sqs.region}") String region, TariffService tariffService,
            UserTariffsSubscriptionsService userTariffsSubscriptionsService, ObjectMapper objectMapper) {
        this.sqsClient = SqsClient.builder().region(Region.of(region)).credentialsProvider(credentialsProvider).build();
        this.tariffService = tariffService;
        this.userTariffsSubscriptionsService = userTariffsSubscriptionsService;
        this.objectMapper = objectMapper;
    }

    @Scheduled(cron = "0 0/1 * * * *") // Run every 1 minute
    public void sendScheduledNotification() {
        try {
            List<Tariff> newTariffs = tariffService.findByStartDateToday();
            log.info("New tariffs found for today: {}", newTariffs.size());
            if (newTariffs.isEmpty()) {
                log.info("No new tariffs found for today");
                return;
            }

            for (Tariff tariff : newTariffs) {
                try {
                    // Get subscribers for tariff
                    List<String> subscribers = userTariffsSubscriptionsService
                            .getSubscribersForTariff(tariff.getTariffId());
                    log.info("Subscribers for tariff {}: {}", tariff.getTariffId(), subscribers.size());
                    // Create notification message DTO
                    TariffNotificationMessage notificationMessage = new TariffNotificationMessage();
                    // NOTE: We might need to fix this later
                    notificationMessage.setHsCode(tariff.getHsCodes() != null
                            ? tariff.getHsCodes().stream().findFirst().map(Object::toString).orElse(null)
                            : null);
                    notificationMessage
                            .setStartDate(tariff.getStartDate() != null ? tariff.getStartDate().toString() : null);
                    notificationMessage.setRate(tariff.getRate() != null ? tariff.getRate().toString() : null);
                    notificationMessage
                            .setOrigin(tariff.getOriginCountry() != null ? tariff.getOriginCountry().getName() : null);
                    notificationMessage.setDestination(
                            tariff.getDestinationCountry() != null ? tariff.getDestinationCountry().getName() : null);
                    notificationMessage.setDescription(tariff.getDescription());
                    notificationMessage.setSubscribers(subscribers);

                    // Serialize to JSON
                    String messageBody = objectMapper.writeValueAsString(notificationMessage);

                    log.info("Queue URL: {}", queueUrl);
                    log.info("Message body: {}", messageBody);
                    // Send to SQS and change region to ap-southeast-1
                    SendMessageRequest request = SendMessageRequest.builder().queueUrl(queueUrl)
                            .messageBody(messageBody).build();

                    sqsClient.sendMessage(request);
                    log.info("Successfully sent notification for tariff ID: {}", tariff.getTariffId());

                } catch (JsonProcessingException e) {
                    log.error("Error serializing notification message for tariff ID: {}", tariff.getTariffId(), e);
                } catch (Exception e) {
                    log.error("Error sending notification for tariff ID: {}", tariff.getTariffId(), e);
                }
            }

        } catch (Exception e) {
            log.error("Error in scheduled notification process: {}", e.getMessage(), e);
        }
    }
}
