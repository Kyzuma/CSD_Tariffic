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
        return repo.findById(id).orElseThrow(() -> new RuntimeException("DestinationCharge not found with id " + id));
    }

    public DestinationCharges create(DestinationCharges charge) {
        return repo.save(charge);
    }

    public DestinationCharges update(Long id, DestinationCharges updated) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Cannot update — DestinationCharge not found with id " + id);
        }
        updated.setId(id);
        return repo.save(updated);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Cannot delete — DestinationCharge not found with id " + id);
        }
        repo.deleteById(id);
    }

}
