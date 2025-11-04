package com.restservice.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_saved_tariffs")
@Data
@NoArgsConstructor
public class UserSavedTariffs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "tariff_name")
    @NotNull
    @NotBlank
    private String tariffName;

    @Column(name = "product_price")
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal productPrice;

    @Column(name = "import_price")
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal importPrice;

    @Column(name = "origin_country_name")
    private String originCountryName;

    @Column(name = "origin_country_iso", length = 3)
    private String originCountryIso;

    @Column(name = "destination_country_name")
    private String destinationCountryName;

    @Column(name = "destination_country_iso", length = 3)
    private String destinationCountryIso;

    @Column(name = "hs_code_label")
    private String hsCodeLabel;

    @Column(name = "tariff_rate")
    private BigDecimal tariffRate;

    @Column(name = "uuid")
    @NotNull
    private String uuid;
}
