package com.restservice.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.restservice.model.UserTariffsSubscriptions;
import com.restservice.service.UserTariffsSubscriptionsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/usertariffssubscriptions")
@Tag(name = "User Tariff Subscriptions", description = "Manage user subscriptions to tariffs")
public class UserTariffsSubscriptionsController {

    private static final Logger LOG = LoggerFactory.getLogger(UserTariffsSubscriptionsController.class);

    private final UserTariffsSubscriptionsService userTariffsSubscriptionsService;

    public UserTariffsSubscriptionsController(UserTariffsSubscriptionsService userTariffsSubscriptionsService) {
        this.userTariffsSubscriptionsService = userTariffsSubscriptionsService;
    }

    @PostMapping("/subscribe")
    @Operation(summary = "Subscribe a user to a tariff")
    public ResponseEntity<String> subscribe(@RequestParam String userId, @RequestParam Integer tariffId) {
        try {
            userTariffsSubscriptionsService.subscribe(userId, tariffId);
            return ResponseEntity.ok("Successfully subscribed");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/unsubscribe")
    @Operation(summary = "Unsubscribe a user from a tariff")
    public ResponseEntity<String> unsubscribe(@RequestParam String userId, @RequestParam Integer tariffId) {
        try {
            userTariffsSubscriptionsService.unsubscribe(userId, tariffId);
            return ResponseEntity.ok("Successfully unsubscribed");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/usersubscriptions")
    @Operation(summary = "List a user's tariff subscriptions")
    public ResponseEntity<List<UserTariffsSubscriptions>> getUserSubscriptions(
            @RequestBody Map<String, String> request) {
        String userId = request.get("userId");
        LOG.info("Getting user subscriptions for user: {}", userId);
        List<UserTariffsSubscriptions> subscriptions = userTariffsSubscriptionsService.getUserSubscriptions(userId);
        LOG.info("User subscriptions: {}", subscriptions);
        return ResponseEntity.ok(subscriptions);
    }
}
