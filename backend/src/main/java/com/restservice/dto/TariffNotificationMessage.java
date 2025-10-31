package com.restservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class TariffNotificationMessage {

    @JsonProperty("hsCode")
    private String hsCode;

    @JsonProperty("startDate")
    private String startDate;

    @JsonProperty("rate")
    private String rate;

    @JsonProperty("origin")
    private String origin;

    @JsonProperty("destination")
    private String destination;

    @JsonProperty("description")
    private String description;

    @JsonProperty("tariffId")
    private Integer tariffId;

    @JsonProperty("subscribers")
    private List<String> subscribers;
}
