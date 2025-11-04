package com.restservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "hs_code", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"hs_cat_code", "hs_head_code", "hs_sub_code"})})
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonIgnoreProperties({"hsHeading", "tariffs"})
public class HsCode {

    @Id
    @Column(name = "hs_code", length = 6)
    @EqualsAndHashCode.Include
    private String hsCode;

    @Column(name = "hs_sub_code", length = 2, nullable = false)
    private String hsSubCode;

    @Column(length = 750)
    private String description;

    @ManyToOne
    @JoinColumns({@JoinColumn(name = "hs_cat_code", referencedColumnName = "hs_cat_code"),
            @JoinColumn(name = "hs_head_code", referencedColumnName = "hs_head_code")})
    private HsHeading hsHeading;

    @ManyToMany(mappedBy = "hsCodes")
    private Set<Tariff> tariffs = new HashSet<>();

}
