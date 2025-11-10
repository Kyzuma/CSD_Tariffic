package com.restservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "destination_charges", uniqueConstraints = @UniqueConstraint(name = "uk_destination_charge_type_country", columnNames = {
        "tax_type", "country_id"}))
@Data
public class DestinationCharge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "country_id")
    private Country country;

    @Column(name = "tax_type", nullable = false)
    private String taxType;

    @Column(nullable = false)
    private BigDecimal rate;

    @Column(name = "applies_to_all_hs_codes", nullable = false)
    private boolean appliesToAllHsCodes = true;

    @ManyToMany
    @JoinTable(name = "destination_charge_hs_code", joinColumns = @JoinColumn(name = "destination_charge_id"), inverseJoinColumns = @JoinColumn(name = "hs_code"))
    private Set<HsCode> hsCodes = new HashSet<>();
}
