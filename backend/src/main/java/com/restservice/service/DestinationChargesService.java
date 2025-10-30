package com.restservice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.restservice.model.DestinationCharges;
import com.restservice.repository.DestinationChargesRepository;

@Service
public class DestinationChargesService {
    private final DestinationChargesRepository repo;

    public DestinationChargesService(DestinationChargesRepository repo) {
        this.repo = repo;
    }

    public List<DestinationCharges> getAll() {
        return repo.findAll();
    }

    public DestinationCharges getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public DestinationCharges create(DestinationCharges charge) {
        return repo.save(charge);
    }

    public DestinationCharges update(Long id, DestinationCharges updated) {
        if (!repo.existsById(id)) {
            return null;
        }
        updated.setId(id);
        return repo.save(updated);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

}
