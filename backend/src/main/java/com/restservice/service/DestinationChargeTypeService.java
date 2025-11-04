package com.restservice.service;

import com.restservice.model.DestinationChargeType;
import com.restservice.repository.DestinationChargeRepository;
import com.restservice.repository.DestinationChargeTypeRepository;
import jakarta.transaction.Transactional;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DestinationChargeTypeService {

    private final DestinationChargeTypeRepository repository;
    private final DestinationChargeRepository destinationChargeRepository;

    public DestinationChargeTypeService(DestinationChargeTypeRepository repository,
            DestinationChargeRepository destinationChargeRepository) {
        this.repository = repository;
        this.destinationChargeRepository = destinationChargeRepository;
    }

    public List<String> findAll() {
        return repository.findAll().stream().map(DestinationChargeType::getType).sorted(Comparator.naturalOrder())
                .toList();
    }

    @Transactional
    public DestinationChargeType create(String rawType) {
        String type = normalize(rawType);
        if (repository.existsById(type)) {
            throw new IllegalArgumentException("Destination charge type already exists: " + type);
        }
        return repository.save(new DestinationChargeType(type));
    }

    @Transactional
    public void rename(String currentRaw, String newRaw) {
        String current = normalize(currentRaw);
        String target = normalize(newRaw);
        if (current.equals(target)) {
            return;
        }
        if (!repository.existsById(current)) {
            throw new IllegalArgumentException("Destination charge type not found: " + current);
        }
        if (repository.existsById(target)) {
            throw new IllegalArgumentException("Destination charge type already exists: " + target);
        }

        repository.save(new DestinationChargeType(target));
        repository.flush();
        destinationChargeRepository.updateType(current, target);
        repository.deleteById(current);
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
