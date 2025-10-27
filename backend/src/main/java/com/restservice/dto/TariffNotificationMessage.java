package com.restservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record TariffNotificationMessage(
    @JsonProperty("tariffId") Integer tariffId,
    @JsonProperty("hsCode") String hsCode,
    @JsonProperty("startDate") LocalDateTime startDate,
    @JsonProperty("rate") BigDecimal rate,
    @JsonProperty("origin") String origin,
    @JsonProperty("destination") String destination,
    @JsonProperty("description") String description,
    @JsonProperty("subscribers") List<String> subscribers
) {
    public TariffNotificationMessage {
        // Defensive copying for subscribers list
        subscribers = subscribers != null ? List.copyOf(subscribers) : List.of();
    }
}
