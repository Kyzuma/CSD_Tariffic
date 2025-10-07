package com.restservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
@Entity
@Table(name = "hs_heading")
@IdClass(HsHeadingId.class)
public class HsHeading {

    // Default constructor (required by JPA)
    public HsHeading() {
    }

    @Id
    @Column(name = "hs_cat_code", length = 2)
    private String hsCatCode;

    @Id
    @Column(name = "hs_head_code", length = 2)
    private String hsHeadCode;

    @Column(length = 750)
    private String description;

    @ManyToOne
    @JoinColumn(name = "hs_cat_code", insertable = false, updatable = false)
    private HsCategory hsCategory;

    @OneToMany(mappedBy = "hsHeading")
    private List<HsCode> hsCodes;

    // Getter and Setter methods
    public String getHsCatCode() {
        return hsCatCode;
    }

    public void setHsCatCode(String hsCatCode) {
        this.hsCatCode = hsCatCode;
    }

    public String getHsHeadCode() {
        return hsHeadCode;
    }

    public void setHsHeadCode(String hsHeadCode) {
        this.hsHeadCode = hsHeadCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public HsCategory getHsCategory() {
        return hsCategory;
    }

    public void setHsCategory(HsCategory hsCategory) {
        this.hsCategory = hsCategory;
    }

    public List<HsCode> getHsCodes() {
        return hsCodes;
    }

    public void setHsCodes(List<HsCode> hsCodes) {
        this.hsCodes = hsCodes;
    }

    @Override
    public String toString() {
        // only include primitive/scalar fields, not relationships
        return "HsHeading{hsCatCode='" + hsCatCode + "', hsHeadCode='" + hsHeadCode + "', description='" + description
                + "'}";
    }
}
