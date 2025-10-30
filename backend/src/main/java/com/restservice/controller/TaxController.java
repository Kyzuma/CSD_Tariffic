package com.restservice.controller;

import com.restservice.model.HsCode;
import com.restservice.model.Tax;
import com.restservice.repository.HsCodeRepository;
import com.restservice.service.TaxService;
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
@RequestMapping("/tax")
public class TaxController {

    private final TaxService taxService;
    private final HsCodeRepository hsCodeRepository;

    public TaxController(TaxService taxService, HsCodeRepository hsCodeRepository) {
        this.taxService = taxService;
        this.hsCodeRepository = hsCodeRepository;
    }

    @PostMapping
    public ResponseEntity<Tax> createTax(@RequestBody Tax tax) {
        hydrateHsCodes(tax);
        Tax created = taxService.create(tax);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Tax>> getAllTaxes() {
        return ResponseEntity.ok(taxService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tax> getTaxById(@PathVariable Long id) {
        Tax tax = taxService.getById(id);
        if (tax == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(tax);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tax> updateTax(@PathVariable Long id, @RequestBody Tax tax) {
        hydrateHsCodes(tax);
        Tax updated = taxService.update(id, tax);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTax(@PathVariable Long id) {
        Tax tax = taxService.getById(id);
        if (tax == null) {
            return ResponseEntity.notFound().build();
        }
        taxService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private void hydrateHsCodes(Tax tax) {
        if (tax == null) {
            return;
        }
        if (tax.isAppliesToAllHsCodes()) {
            tax.getHsCodes().clear();
            return;
        }

        Set<HsCode> resolved = tax.getHsCodes() == null
                ? new LinkedHashSet<>()
                : tax.getHsCodes().stream().filter(Objects::nonNull).map(hs -> hs.getHsCode()).filter(Objects::nonNull)
                        .map(code -> hsCodeRepository.findByHsCode(code)
                                .orElseThrow(() -> new IllegalArgumentException("Invalid HS Code: " + code)))
                        .collect(Collectors.toCollection(LinkedHashSet::new));
        tax.setAppliesToAllHsCodes(false);
        tax.setHsCodes(resolved);
    }
}
