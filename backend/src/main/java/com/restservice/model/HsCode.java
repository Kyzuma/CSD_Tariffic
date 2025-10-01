package com.restservice.model;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "hs_code", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"hs_cat_code", "hs_head_code", "hs_sub_code"})})
@Data
@NoArgsConstructor
public class HsCode {

    @Id
    @Column(name = "hs_code", length = 6)
    private String hsCode;

    @Column(name = "hs_sub_code", length = 2, nullable = false)
    private String hsSubCode;

    @Column(length = 750)
    private String description;

    @ManyToOne
    @JoinColumns({@JoinColumn(name = "hs_cat_code", referencedColumnName = "hs_cat_code"),
            @JoinColumn(name = "hs_head_code", referencedColumnName = "hs_head_code")})
    private HsHeading hsHeading;

    @OneToMany(mappedBy = "hsCode")
    private List<Tariff> tariffs;

    @Override
    public String toString() {
        // only include primitive/scalar fields, not relationships
        return "HsCode{hsCode='" + hsCode + "'}";
    }

    // Getter and Setter methods
    public String getHsCode() {
        return hsCode;
    }

    public void setHsCode(String hsCode) {
        this.hsCode = hsCode;
    }

    public String getHsSubCode() {
        return hsSubCode;
    }

    public void setHsSubCode(String hsSubCode) {
        this.hsSubCode = hsSubCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public HsHeading getHsHeading() {
        return hsHeading;
    }

    public void setHsHeading(HsHeading hsHeading) {
        this.hsHeading = hsHeading;
    }

    public List<Tariff> getTariffs() {
        return tariffs;
    }

    public void setTariffs(List<Tariff> tariffs) {
        this.tariffs = tariffs;
    }
}
