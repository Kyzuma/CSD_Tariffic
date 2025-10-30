package com.restservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bilateral_trade_term_type")
@Data
@NoArgsConstructor
public class BilateralTradeTermType {

    @Id
    @Column(name = "type", length = 50, nullable = false)
    private String type;

    public BilateralTradeTermType(String type) {
        this.type = type;
    }
}
