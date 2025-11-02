package com.restservice.service;

import com.restservice.model.DestinationCharge;
import com.restservice.repository.DestinationChargeRepository;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class DestinationChargeService {

    private final DestinationChargeRepository repo;

    public DestinationChargeService(DestinationChargeRepository repo) {
        this.repo = repo;
    }

    public DestinationCharge create(DestinationCharge charge) {
        normaliseHsCodes(charge);
        return repo.save(charge);
    }

    public List<DestinationCharge> getAll() {
        return repo.findAll();
    }

    public DestinationCharge getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public DestinationCharge update(Long id, DestinationCharge updatedCharge) {
        DestinationCharge charge = repo.findById(id).orElse(null);
        if (charge != null) {
            charge.setCountry(updatedCharge.getCountry());
            charge.setProduct(updatedCharge.getProduct());
            charge.setRate(updatedCharge.getRate());
            charge.setTaxType(updatedCharge.getTaxType());
            charge.setAppliesToAllHsCodes(updatedCharge.isAppliesToAllHsCodes());
            charge.getHsCodes().clear();
            if (!charge.isAppliesToAllHsCodes() && updatedCharge.getHsCodes() != null) {
                charge.getHsCodes().addAll(updatedCharge.getHsCodes());
            }
            normaliseHsCodes(charge);
            return repo.save(charge);
        }
        return null;
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    @Transactional
    public List<DestinationCharge> findByHsCodeAndDestinationIso(String hsCode, String destinationIso) {
        if (destinationIso == null || destinationIso.isBlank()) {
            return List.of();
        }
        return repo.findByHsCodeAndDestinationIso((hsCode == null || hsCode.isBlank()) ? null : hsCode.trim(),
                destinationIso.trim());
    }

    private void normaliseHsCodes(DestinationCharge charge) {
        if (charge == null) {
            return;
        }
        if (charge.isAppliesToAllHsCodes()) {
            charge.getHsCodes().clear();
        } else if (charge.getHsCodes() == null || charge.getHsCodes().isEmpty()) {
            throw new IllegalStateException(
                    "At least one HS code is required when appliesToAllHsCodes is false for destination charges.");
        }
    }
}
