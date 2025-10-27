package com.restservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restservice.dto.TariffNotificationMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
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
public class ScheduledNotificationService {

  private final SqsClient sqsClient;
  private final TariffService tariffService;
  private final UserTariffsSubscriptionsService userTariffsSubscriptionsService;
  private final ObjectMapper objectMapper;

  @Value("${aws.sqs.queue.url}")
  private String queueUrl;

  @Autowired
  public ScheduledNotificationService(AwsCredentialsProvider credentialsProvider,
      @Value("${VITE_COGNITO_REGION}") String region,
      TariffService tariffService,
      UserTariffsSubscriptionsService userTariffsSubscriptionsService,
      ObjectMapper objectMapper) {
    this.sqsClient = SqsClient.builder()
        .region(Region.of(region))
        .credentialsProvider(credentialsProvider)
        .build();
    this.tariffService = tariffService;
    this.userTariffsSubscriptionsService = userTariffsSubscriptionsService;
    this.objectMapper = objectMapper;
  }

  @Scheduled(cron = "0 0 0 * * *") // Run at midnight every day
  public void sendScheduledNotification() {
    try {
      List<Tariff> newTariffs = tariffService.findByStartDateToday();

      if (newTariffs.isEmpty()) {
        log.info("No new tariffs found for today");
        return;
      }

      for (Tariff tariff : newTariffs) {
        try {
          // Get subscribers for tariff
          List<String> subscribers = userTariffsSubscriptionsService.getSubscribersForTariff(tariff.getTariffId());

          // Create notification message DTO
          TariffNotificationMessage notificationMessage = new TariffNotificationMessage(
              tariff.getTariffId(),
              tariff.getHsCode() != null ? tariff.getHsCode().getHsCode() : null,
              tariff.getStartDate(),
              tariff.getRate(),
              tariff.getOriginCountry() != null ? tariff.getOriginCountry().getName() : null,
              tariff.getDestinationCountry() != null ? tariff.getDestinationCountry().getName() : null,
              tariff.getDescription(),
              subscribers);

          // Serialize to JSON
          String messageBody = objectMapper.writeValueAsString(notificationMessage);

          // Send to SQS
          SendMessageRequest request = SendMessageRequest.builder()
              .queueUrl(queueUrl)
              .messageBody(messageBody)
              .build();

          sqsClient.sendMessage(request);
          log.info("Successfully sent notification for tariff ID: {}", tariff.getTariffId());

        } catch (JsonProcessingException e) {

        } catch (Exception e) {

        }
      }

    } catch (Exception e) {
      log.error("Error in scheduled notification process: {}", e.getMessage(), e);
    }
  }
}
