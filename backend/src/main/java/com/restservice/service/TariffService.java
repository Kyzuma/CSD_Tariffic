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

    public TariffService(TariffRepository repo){
        this.repo = repo;
    }

    //create
    @Transactional
    public Tariff create(Tariff tariff){
        List<Tariff> existing = repo.findByHsCodeAndOriginIsoAndDestinationIso(
            tariff.getHsCode().getHsCode(),
            tariff.getOriginCountry().getIsocode(),
            tariff.getDestinationCountry().getIsocode()
        );

        if (!existing.isEmpty()) {
            throw new IllegalStateException(
                "Tariff already exists for this HS Code, origin, and destination"
            );
        }
        return repo.save(tariff);
    }

    //Get the list of all Tariffs
    @Transactional
    public List<Tariff> getAll() {
        return repo.findAll();
    }

    //Get by each tariff_id (according to db design)
    @Transactional
    public Tariff getById(Integer tariff_id) {
        return repo.findById(tariff_id).orElse(null);
    }

    public Tariff update(Integer id, Tariff updatedTariff){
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

    //Delete selected tarrif by tarrif_id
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

    @Transactional
    public Tariff findActiveConflict(String hsCode, String originIso, String destIso) {
        List<Tariff> existing = repo.findByHsCodeAndOriginIsoAndDestinationIso(hsCode, originIso, destIso);

        // return the first tariff with no endDate (active one)
        return existing.stream()
                .filter(t -> t.getEndDate() == null)
                .findFirst()
                .orElse(null);
    }

    @Transactional
    public Tariff createWithHistory(Tariff newTariff, boolean confirm) {
        Tariff existingActive = findActiveConflict(
            newTariff.getHsCode().getHsCode(),
            newTariff.getOriginCountry().getIsocode(),
            newTariff.getDestinationCountry().getIsocode()
        );

        if (existingActive != null && confirm) {
            existingActive.setEndDate(newTariff.getStartDate());
            repo.save(existingActive);
        } else if (existingActive != null && !confirm) {
            throw new IllegalStateException("Conflict detected but confirm flag not set");
        }

        return repo.save(newTariff);
    }

}
