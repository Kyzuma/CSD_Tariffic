package com.restservice.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.restservice.model.Country;
import com.restservice.model.HsCode;
import com.restservice.model.Tariff;
import com.restservice.repository.TariffRepository;

import jakarta.transaction.Transactional;

@Service
public class TariffService {
    private TariffRepository repo;

    public TariffService(TariffRepository repo) {
        this.repo = repo;
    }

    // Get the list of all Tariffs
    @Transactional
    public List<Tariff> getAll() {
        return repo.findAll();
    }

    // Get by each tariff_id (according to db design)
    @Transactional
    public Tariff getById(Integer tariff_id) {
        return repo.findById(tariff_id).orElse(null);
    }

    public Tariff update(Integer id, Tariff updatedTariff) {
        Tariff existing = repo.findById(id).orElse(null);
        if (existing != null) {
            existing.setRate(updatedTariff.getRate());
            existing.setDescription(updatedTariff.getDescription());
            existing.setStartDate(updatedTariff.getStartDate());
            existing.setEndDate(updatedTariff.getEndDate());
            existing.setHsCode(updatedTariff.getHsCode());
            existing.setOriginCountry(updatedTariff.getOriginCountry());
            existing.setDestinationCountry(updatedTariff.getDestinationCountry());
            return repo.save(existing);
        }
        return null;
    }

    // Delete selected tarrif by tarrif_id
    public void delete(Integer tarrif_id) {
        repo.deleteById(tarrif_id);
    }

    public List<Tariff> findByHsCodeString(String hsCode) {
        return repo.findByHsCodeString(hsCode);
    }

    public List<Tariff> findActiveTariffs() {
        return repo.findActiveTariffs(LocalDateTime.now());
    }

    public List<Tariff> findByHsCodeAndDestinationCountry(HsCode hsCode, Country destination) {
        return repo.findByHsCodeAndDestinationCountry(hsCode, destination);
    }

    public List<Tariff> findActiveTariffsByHsCodeAndDestination(String hsCode, Long destinationCountryId) {
        return repo.findActiveTariffsByHsCodeAndDestination(hsCode, destinationCountryId, LocalDateTime.now());
    }

    public List<Tariff> findActiveTariffsByHsCode(String hsCode) {
        return repo.findActiveTariffsByHsCode(hsCode, LocalDateTime.now());
    }

    @Transactional
    public Tariff findActiveConflict(String hsCode, String originIso, String destIso) {
        List<Tariff> existing = repo.findByHsCodeAndOriginIsoAndDestinationIso(hsCode, originIso, destIso);
        return existing.stream().filter(t -> t.getEndDate() == null).findFirst().orElse(null);
    }

    @Transactional
    public Tariff create(Tariff tariff) {
        return doCreateWithRules(tariff, false);
    }

    @Transactional
    public Tariff createWithHistory(Tariff newTariff, boolean confirm) {
        return doCreateWithRules(newTariff, confirm);
    }

    private Tariff doCreateWithRules(Tariff newTariff, boolean confirm) {
        List<Tariff> existing = repo.findByHsCodeAndOriginIsoAndDestinationIso(newTariff.getHsCode().getHsCode(),
                newTariff.getOriginCountry().getIsocode(), newTariff.getDestinationCountry().getIsocode());
        if (newTariff.getEndDate() != null && !newTariff.getEndDate().isAfter(newTariff.getStartDate())) {
            throw new IllegalStateException("End date must be after start date for the new tariff.");
        }

        for (Tariff old : existing) {
            if (old.getEndDate() == null) {
                if (confirm) {
                    old.setEndDate(newTariff.getStartDate());
                    repo.save(old);
                } else {
                    throw new IllegalStateException("Conflict detected: active tariff exists. Confirm to close it.");
                }
            } else {
                if (!newTariff.getStartDate().isAfter(old.getEndDate())) {
                    throw new IllegalStateException("New start date must be after existing tariff period: "
                            + old.getStartDate() + " - " + old.getEndDate());
                }
            }
        }
        return repo.save(newTariff);
    }

    @Transactional
    public List<Tariff> getAllSortedByRate(String order) {
        if ("desc".equalsIgnoreCase(order)) {
            return repo.findAllOrderByRateDesc();
        } else {
            return repo.findAllOrderByRateAsc();
        }
    }

}
