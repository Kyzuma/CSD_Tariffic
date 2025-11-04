package com.restservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@JsonIgnoreProperties({"hsHeadings"})
public class HsCategory {

    @Id
    @Column(name = "hs_cat_code", length = 2)
    private String hsCatCode;

    @Column(length = 750)
    private String description;

    @OneToMany(mappedBy = "hsCategory")
    private List<HsHeading> hsHeadings;
}
