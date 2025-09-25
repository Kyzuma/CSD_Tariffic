package com.restservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "country", uniqueConstraints = {
    @UniqueConstraint(columnNames = { "name", "isocode" })
})
@Data
@NoArgsConstructor
public class Country {

    private @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    private String name;
    private String isocode;

    public String getIsocode() {
        return isocode;
    }

}
