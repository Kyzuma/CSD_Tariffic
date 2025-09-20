package com.restservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY) 
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Category category;

    // To add on if needed
    public enum Category{
        ELECTRONICS,
        FOOD,
        CLOTHING,
        MEDICINE
    }

    public Product(String name, Category category){
        this.name = name;
        this.category = category;
    }    
}
