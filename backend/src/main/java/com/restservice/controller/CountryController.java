package com.restservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restservice.model.Country;
import com.restservice.service.CountryService;

@RestController
@RequestMapping("/country")
@Tag(name = "Countries", description = "Country reference data management")
public class CountryController {

    private CountryService countryService;

    public CountryController(CountryService countryService) {
        this.countryService = countryService;
    }

    @PostMapping
    @Operation(summary = "Create a country entry")
    public ResponseEntity<Country> createCountry(@RequestBody Country country) {
        Country created = countryService.create(country);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping("/public")
    @Operation(summary = "List all countries")
    public ResponseEntity<List<Country>> getAllCountries() {
        return ResponseEntity.ok(countryService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a country by id")
    public ResponseEntity<Country> getCountryById(@PathVariable Long id) {
        Country country = countryService.getById(id);
        if (country == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(country);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing country")
    public ResponseEntity<Country> updateCountry(@PathVariable Long id, @RequestBody Country country) {
        Country updated = countryService.update(id, country);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a country by id")
    public ResponseEntity<Void> deleteCountry(@PathVariable Long id) {
        Country country = countryService.getById(id);
        if (country == null) {
            return ResponseEntity.notFound().build();
        }
        countryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping({"/isocode/{isocode}", "/public/isocode/{isocode}"})
    @Operation(summary = "Find a country by ISO code")
    public ResponseEntity<Country> getCountryByIsocode(@PathVariable String isocode) {
        Country country = countryService.getByIsocode(isocode);
        if (country == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(country);
    }

}
