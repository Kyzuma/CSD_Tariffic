package com.restservice.service;

import com.restservice.model.BilateralTradeTermType;
import com.restservice.repository.BilateralTradeTermTypeRepository;
import com.restservice.repository.TariffRepository;
import jakarta.transaction.Transactional;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BilateralTradeTermTypeService {

    private final BilateralTradeTermTypeRepository repository;
    private final TariffRepository tariffRepository;

    public BilateralTradeTermTypeService(BilateralTradeTermTypeRepository repository,
            TariffRepository tariffRepository) {
        this.repository = repository;
        this.tariffRepository = tariffRepository;
    }

    public List<String> findAll() {
        return repository.findAll().stream().map(BilateralTradeTermType::getType).sorted(Comparator.naturalOrder())
                .toList();
    }

    @Transactional
    public BilateralTradeTermType create(String rawType) {
        String type = normalize(rawType);
        if (repository.existsById(type)) {
            throw new IllegalArgumentException("Trade term type already exists: " + type);
        }
        return repository.save(new BilateralTradeTermType(type));
    }

    @Transactional
    public void rename(String currentRaw, String newRaw) {
        String current = normalize(currentRaw);
        String target = normalize(newRaw);
        if (current.equals(target)) {
            return;
        }
        if (!repository.existsById(current)) {
            throw new IllegalArgumentException("Trade term type not found: " + current);
        }
        if (repository.existsById(target)) {
            throw new IllegalArgumentException("Trade term type already exists: " + target);
        }

        // insert new type to satisfy FK constraint, then update references and delete
        // old
        repository.save(new BilateralTradeTermType(target));
        repository.flush();
        tariffRepository.updateType(current, target);
        repository.deleteById(current);
    }

    public String requireExisting(String rawType) {
        String type = normalize(rawType);
        if (!repository.existsById(type)) {
            throw new IllegalArgumentException("Unknown trade term type: " + type);
        }
        return type;
    }

    private String normalize(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Type cannot be null");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Type cannot be blank");
        }
        return trimmed;
    }
}
