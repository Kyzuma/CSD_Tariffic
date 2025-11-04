package com.restservice.model;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserTariffsSubscriptionsId implements Serializable {
    private String userId;
    private Integer tariffId;
}
