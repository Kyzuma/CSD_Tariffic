package com.restservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Entity
@Table(name = "hs_heading")
@IdClass(HsHeadingId.class)
@Getter
@Setter
@JsonIgnoreProperties({"hsCategory", "hsCodes"})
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

    @Override
    public String toString() {
        // only include primitive/scalar fields, not relationships
        return "HsHeading{hsCatCode='" + hsCatCode + "', hsHeadCode='" + hsHeadCode + "', description='" + description
                + "'}";
    }
}
