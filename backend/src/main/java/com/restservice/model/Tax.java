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
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "destination_charges")
public class Tax {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "country_id")
    private Country country;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(name = "tax_type", nullable = false)
    private String taxType;

    @Column(nullable = false)
    private BigDecimal rate;

    @Column(name = "applies_to_all_hs_codes", nullable = false)
    private boolean appliesToAllHsCodes = true;

    @ManyToMany
    @JoinTable(name = "destination_charge_hs_code", joinColumns = @JoinColumn(name = "destination_charge_id"), inverseJoinColumns = @JoinColumn(name = "hs_code"))
    private Set<HsCode> hsCodes = new HashSet<>();

    public Tax() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getTaxType() {
        return taxType;
    }

    public void setTaxType(String taxType) {
        this.taxType = taxType;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public boolean isAppliesToAllHsCodes() {
        return appliesToAllHsCodes;
    }

    public void setAppliesToAllHsCodes(boolean appliesToAllHsCodes) {
        this.appliesToAllHsCodes = appliesToAllHsCodes;
    }

    public Set<HsCode> getHsCodes() {
        return hsCodes;
    }

    public void setHsCodes(Set<HsCode> hsCodes) {
        this.hsCodes = hsCodes;
    }
}
