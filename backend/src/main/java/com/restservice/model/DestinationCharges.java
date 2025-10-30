package com.restservice.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "destination_charges")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DestinationCharges {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rate", nullable = false)
    private BigDecimal rate;

    @Column(name = "tax_type")
    private String taxType;

    @Column(name = "country_id", nullable = false)
    private Long countryId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "applies_to_all_hs_codes", nullable = false)
    private boolean appliesToAllHsCodes = true;
}
