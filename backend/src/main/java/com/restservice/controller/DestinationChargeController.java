package com.restservice.controller;

import com.restservice.model.DestinationCharge;
import com.restservice.model.HsCode;
import com.restservice.repository.HsCodeRepository;
import com.restservice.service.DestinationChargeService;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/destination-charges")
public class DestinationChargeController {

    private final DestinationChargeService destinationChargeService;
    private final HsCodeRepository hsCodeRepository;

    public DestinationChargeController(DestinationChargeService destinationChargeService,
            HsCodeRepository hsCodeRepository) {
        this.destinationChargeService = destinationChargeService;
        this.hsCodeRepository = hsCodeRepository;
    }

    @PostMapping
    public ResponseEntity<DestinationCharge> create(@RequestBody DestinationCharge charge) {
        hydrateHsCodes(charge);
        DestinationCharge created = destinationChargeService.create(charge);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping
    public ResponseEntity<List<DestinationCharge>> getAll() {
        return ResponseEntity.ok(destinationChargeService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DestinationCharge> getById(@PathVariable Long id) {
        DestinationCharge charge = destinationChargeService.getById(id);
        if (charge == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(charge);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DestinationCharge> update(@PathVariable Long id, @RequestBody DestinationCharge charge) {
        hydrateHsCodes(charge);
        DestinationCharge updated = destinationChargeService.update(id, charge);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        DestinationCharge charge = destinationChargeService.getById(id);
        if (charge == null) {
            return ResponseEntity.notFound().build();
        }
        destinationChargeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private void hydrateHsCodes(DestinationCharge charge) {
        if (charge == null) {
            return;
        }
        if (charge.isAppliesToAllHsCodes()) {
            charge.getHsCodes().clear();
            return;
        }

        Set<HsCode> resolved = charge.getHsCodes() == null
                ? new LinkedHashSet<>()
                : charge.getHsCodes().stream().filter(Objects::nonNull).map(hs -> hs.getHsCode())
                        .filter(Objects::nonNull)
                        .map(code -> hsCodeRepository.findByHsCode(code)
                                .orElseThrow(() -> new IllegalArgumentException("Invalid HS Code: " + code)))
                        .collect(Collectors.toCollection(LinkedHashSet::new));
        charge.setAppliesToAllHsCodes(false);
        charge.setHsCodes(resolved);
    }
}
