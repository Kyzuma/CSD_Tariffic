package com.csd_tarrific.notification_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class TariffNotificationMessage {
    
    @JsonProperty("hsCodes")
    private List<String> hsCodes;
    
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
