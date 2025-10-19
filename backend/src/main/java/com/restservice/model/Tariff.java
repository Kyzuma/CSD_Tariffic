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

    public BigDecimal getRate() {
        return rate;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public HsCode getHsCode() {
        return hsCode;
    }

    public Country getOriginCountry() {
        return originCountry;
    }

    public Country getDestinationCountry() {
        return destinationCountry;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public void setHsCode(HsCode hsCode) {
        this.hsCode = hsCode;
    }

    public void setOriginCountry(Country originCountry) {
        this.originCountry = originCountry;
    }

    public void setDestinationCountry(Country destinationCountry) {
        this.destinationCountry = destinationCountry;
    }

    public Integer getTariffId() {
        return tariffId;
    }
}
