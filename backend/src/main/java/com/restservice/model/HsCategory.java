package com.restservice.model;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "hs_category")
@Data
@NoArgsConstructor
public class HsCategory {

    @Id
    @Column(name = "hs_cat_code", length = 2)
    private String hsCatCode;

    @Column(length = 750)
    private String description;

    @OneToMany(mappedBy = "hsCategory")
    private List<HsHeading> hsHeadings;

    // Getter and Setter methods
    public String getHsCatCode() {
        return hsCatCode;
    }

    public void setHsCatCode(String hsCatCode) {
        this.hsCatCode = hsCatCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<HsHeading> getHsHeadings() {
        return hsHeadings;
    }

    public void setHsHeadings(List<HsHeading> hsHeadings) {
        this.hsHeadings = hsHeadings;
    }

    @Override
    public String toString() {
        // only include primitive/scalar fields, not relationships
        return "HsCategory{hsCatCode='" + hsCatCode + "'}";
    }
}
