package com.restservice.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tariff")
@Data
@NoArgsConstructor
public class Tariff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tariff_id")
    private Integer tariffId;

    @Column(nullable = false)
    private BigDecimal rate;

    @Column(length = 750, nullable = false)
    private String description;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @ManyToOne
    @JoinColumn(name = "hs_code")
    private HsCode hsCode;

    @ManyToOne
    @JoinColumn(name = "origin_country_id")
    private Country originCountry;

    @ManyToOne
    @JoinColumn(name = "destination_country_id", nullable = false)
    private Country destinationCountry;

    @OneToMany(mappedBy = "tariff", cascade = CascadeType.ALL)
    private List<UserTariffsSubscriptions> userTariffsSubscriptions;
}
