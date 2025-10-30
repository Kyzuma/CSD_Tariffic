package com.restservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.restservice.model.DestinationCharges;
import com.restservice.service.DestinationChargesService;

@RestController
@RequestMapping("/destination-charges")
public class DestinationChargesController {
    private final DestinationChargesService service;

    public DestinationChargesController(DestinationChargesService service) {
        this.service = service;
    }

    @GetMapping
    public List<DestinationCharges> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DestinationCharges> getById(@PathVariable Long id) {
        DestinationCharges charge = service.getById(id);
        return charge != null ? ResponseEntity.ok(charge) : ResponseEntity.notFound().build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DestinationCharges create(@RequestBody DestinationCharges charge) {
        return service.create(charge);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DestinationCharges> update(@PathVariable Long id, @RequestBody DestinationCharges updated) {
        DestinationCharges saved = service.update(id, updated);
        return saved != null ? ResponseEntity.ok(saved) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
