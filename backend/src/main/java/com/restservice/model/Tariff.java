package com.restservice.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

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
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bilateral_trade_terms")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Tariff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tariff_id")
    @EqualsAndHashCode.Include
    private Integer tariffId;

    @Column(nullable = false)
    private BigDecimal rate;

    @Column(length = 750, nullable = false)
    private String description;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "type", length = 50, nullable = false)
    private String type = "tariff";

    @Column(name = "applies_to_all_hs_codes", nullable = false)
    private boolean appliesToAllHsCodes = true;

    @ManyToMany
    @JoinTable(name = "bilateral_trade_term_hs_code", joinColumns = @JoinColumn(name = "bilateral_trade_term_id", referencedColumnName = "tariff_id"), inverseJoinColumns = @JoinColumn(name = "hs_code", referencedColumnName = "hs_code"))
    private Set<HsCode> hsCodes = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "origin_country_id")
    private Country originCountry;

    @ManyToOne
    @JoinColumn(name = "destination_country_id", nullable = false)
    private Country destinationCountry;
}
