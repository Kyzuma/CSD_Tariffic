package com.restservice.service;

import com.restservice.model.Country;
import com.restservice.repository.CountryRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CountryService {

    private CountryRepository repo;

    public CountryService(CountryRepository repo) {
        this.repo = repo;
    }

    public Country create(Country country) {
        return repo.save(country);
    }

    public List<Country> getAll() {
        return repo.findAll();
    }

    public Country getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public Country update(Long id, Country updatedCountry) {
        Country country = repo.findById(id).orElse(null);
        if (country != null) {
            country.setName(updatedCountry.getName());
            country.setIsocode(updatedCountry.getIsocode());
            return repo.save(country);
        }
        return null;
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public Country getByIsocode(String isocode) {
        return repo.findByIsocode(isocode).orElse(null);
    }
}
