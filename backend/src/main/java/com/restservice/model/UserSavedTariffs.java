package com.restservice.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

    @ManyToOne
    @JoinColumn(name = "tariff_id")
    @NotNull
    private Tariff tariff;

    @Column(name = "uuid")
    @NotNull
    private String uuid;

    public Integer getId() {
        return id;
    }

    public String getTariffName() {
        return tariffName;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public BigDecimal getImportPrice() {
        return importPrice;
    }

    public Tariff getTariff() {
        return tariff;
    }

    public String getUuid() {
        return uuid;
    }
}
