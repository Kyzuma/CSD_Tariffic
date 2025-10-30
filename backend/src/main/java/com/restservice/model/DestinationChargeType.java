package com.restservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "destination_charge_type")
@Data
@NoArgsConstructor
public class DestinationChargeType {

    @Id
    @Column(name = "type", length = 50, nullable = false)
    private String type;

    public DestinationChargeType(String type) {
        this.type = type;
    }
}
