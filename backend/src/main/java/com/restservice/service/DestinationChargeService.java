package com.restservice.service;

import com.restservice.model.DestinationCharge;
import com.restservice.repository.DestinationChargeRepository;
import java.util.HashSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DestinationChargeService {

    private final DestinationChargeRepository repo;

    public DestinationChargeService(DestinationChargeRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public DestinationCharge create(DestinationCharge charge) {
        normaliseHsCodes(charge);
        DestinationCharge saved = repo.save(charge);
        initialiseRelations(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<DestinationCharge> getAll() {
        List<DestinationCharge> charges = repo.findAll();
        charges.forEach(this::initialiseRelations);
        return charges;
    }

    @Transactional(readOnly = true)
    public DestinationCharge getById(Long id) {
        DestinationCharge charge = repo.findById(id).orElse(null);
        initialiseRelations(charge);
        return charge;
    }

    @Transactional
    public DestinationCharge update(Long id, DestinationCharge updatedCharge) {
        DestinationCharge charge = repo.findById(id).orElse(null);
        if (charge != null) {
            charge.setCountry(updatedCharge.getCountry());
            charge.setRate(updatedCharge.getRate());
            charge.setTaxType(updatedCharge.getTaxType());
            charge.setAppliesToAllHsCodes(updatedCharge.isAppliesToAllHsCodes());
            charge.getHsCodes().clear();
            if (!charge.isAppliesToAllHsCodes() && updatedCharge.getHsCodes() != null) {
                charge.getHsCodes().addAll(updatedCharge.getHsCodes());
            }
            normaliseHsCodes(charge);
            DestinationCharge saved = repo.save(charge);
            initialiseRelations(saved);
            return saved;
        }
        return null;
    }

    @Transactional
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
        if (charge.getHsCodes() == null) {
            charge.setHsCodes(new HashSet<>());
        }
        if (charge.isAppliesToAllHsCodes()) {
            charge.getHsCodes().clear();
        } else if (charge.getHsCodes().isEmpty()) {
            throw new IllegalStateException(
                    "At least one HS code is required when appliesToAllHsCodes is false for destination charges.");
        }
    }

    private void initialiseRelations(DestinationCharge charge) {
        if (charge == null) {
            return;
        }
        if (charge.getCountry() != null) {
            charge.getCountry().getName();
        }
        if (charge.getHsCodes() != null) {
            charge.getHsCodes().forEach(hs -> {
                hs.getHsCode();
                if (hs.getHsHeading() != null) {
                    hs.getHsHeading().getHsHeadCode();
                }
            });
        }
    }
}
