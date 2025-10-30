package com.restservice.service;

import com.restservice.model.Tax;
import com.restservice.repository.TaxRepository;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class TaxService {

    private TaxRepository repo;

    public TaxService(TaxRepository repo) {
        this.repo = repo;
    }

    public Tax create(Tax tax) {
        normaliseHsCodes(tax);
        return repo.save(tax);
    }

    public List<Tax> getAll() {
        return repo.findAll();
    }

    public Tax getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public Tax update(Long id, Tax updatedTax) {
        Tax tax = repo.findById(id).orElse(null);
        if (tax != null) {
            tax.setCountry(updatedTax.getCountry());
            tax.setProduct(updatedTax.getProduct());
            tax.setRate(updatedTax.getRate());
            tax.setTaxType(updatedTax.getTaxType());
            tax.setAppliesToAllHsCodes(updatedTax.isAppliesToAllHsCodes());
            tax.getHsCodes().clear();
            if (!tax.isAppliesToAllHsCodes() && updatedTax.getHsCodes() != null) {
                tax.getHsCodes().addAll(updatedTax.getHsCodes());
            }
            normaliseHsCodes(tax);
            return repo.save(tax);
        }
        return null;
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    @Transactional
    public List<Tax> findByHsCodeAndDestinationIso(String hsCode, String destinationIso) {
        if (destinationIso == null || destinationIso.isBlank()) {
            return List.of();
        }
        return repo.findByHsCodeAndDestinationIso((hsCode == null || hsCode.isBlank()) ? null : hsCode.trim(),
                destinationIso.trim());
    }

    private void normaliseHsCodes(Tax tax) {
        if (tax == null) {
            return;
        }
        if (tax.isAppliesToAllHsCodes()) {
            tax.getHsCodes().clear();
        } else if (tax.getHsCodes() == null || tax.getHsCodes().isEmpty()) {
            throw new IllegalStateException(
                    "At least one HS code is required when appliesToAllHsCodes is false for destination charges.");
        }
    }
}
