package com.restservice.controller;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restservice.model.Country;
import com.restservice.model.DestinationCharge;
import com.restservice.model.HsCode;
import com.restservice.repository.CountryRepository;
import com.restservice.repository.DestinationChargeTypeRepository;
import com.restservice.repository.HsCodeRepository;
import com.restservice.service.DestinationChargeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/destinationCharges")
@Tag(name = "Destination Charges", description = "Manage destination charge rules")
public class DestinationChargeController {

    private final DestinationChargeService destinationChargeService;
    private final HsCodeRepository hsCodeRepository;
    private final CountryRepository countryRepository;
    private final DestinationChargeTypeRepository destinationChargeTypeRepository;

    public DestinationChargeController(DestinationChargeService destinationChargeService,
            HsCodeRepository hsCodeRepository, CountryRepository countryRepository,
            DestinationChargeTypeRepository destinationChargeTypeRepository) {
        this.destinationChargeService = destinationChargeService;
        this.hsCodeRepository = hsCodeRepository;
        this.countryRepository = countryRepository;
        this.destinationChargeTypeRepository = destinationChargeTypeRepository;
    }

    public record ErrorResponse(String code, String message) {
    }

    public record DestinationChargeRequest(String taxTypeId, BigDecimal rate, Boolean appliesToAllHsCodes,
            List<String> hsCodeIds, Long countryId) {
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a destination charge definition")
    public ResponseEntity<Object> create(@RequestBody DestinationChargeRequest request) {
        try {
            DestinationCharge charge = buildCharge(request);
            hydrateHsCodes(charge);
            DestinationCharge created = destinationChargeService.create(charge);
            return ResponseEntity.status(201).body(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("INVALID_HS_CODE", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("INVALID_DATA", ex.getMessage()));
        }
    }

    @GetMapping({"", "/", "/public"})
    @Operation(summary = "List destination charges")
    public ResponseEntity<List<DestinationCharge>> getAll() {
        return ResponseEntity.ok(destinationChargeService.getAll());
    }

    @GetMapping({"/{id}", "/public/{id}"})
    @Operation(summary = "Retrieve a destination charge by id")
    public ResponseEntity<DestinationCharge> getById(@PathVariable Long id) {
        DestinationCharge charge = destinationChargeService.getById(id);
        if (charge == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(charge);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an existing destination charge")
    public ResponseEntity<Object> update(@PathVariable Long id, @RequestBody DestinationChargeRequest request) {
        try {
            DestinationCharge charge = buildCharge(request);
            hydrateHsCodes(charge);
            DestinationCharge updated = destinationChargeService.update(id, charge);
            if (updated == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("INVALID_HS_CODE", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("INVALID_DATA", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a destination charge")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        DestinationCharge charge = destinationChargeService.getById(id);
        if (charge == null) {
            return ResponseEntity.notFound().build();
        }
        destinationChargeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private DestinationCharge buildCharge(DestinationChargeRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        DestinationCharge charge = new DestinationCharge();
        charge.setTaxType(resolveTaxType(request.taxTypeId()));
        charge.setRate(resolveRate(request.rate()));
        charge.setAppliesToAllHsCodes(resolveAppliesToAll(request.appliesToAllHsCodes()));
        charge.setCountry(resolveCountry(request.countryId()));

        Set<HsCode> incomingHsCodes = (request.hsCodeIds() == null ? List.<String>of() : request.hsCodeIds()).stream()
                .filter(Objects::nonNull).map(String::trim).filter(code -> !code.isEmpty()).map(code -> {
                    HsCode hs = new HsCode();
                    hs.setHsCode(code);
                    return hs;
                }).collect(Collectors.toCollection(LinkedHashSet::new));
        charge.setHsCodes(incomingHsCodes);
        return charge;
    }

    private boolean resolveAppliesToAll(Boolean appliesToAllHsCodes) {
        if (appliesToAllHsCodes == null) {
            return true;
        }
        return appliesToAllHsCodes;
    }

    private BigDecimal resolveRate(BigDecimal rate) {
        if (rate == null) {
            throw new IllegalArgumentException("Rate is required");
        }
        return rate;
    }

    private String resolveTaxType(String taxTypeId) {
        if (taxTypeId == null || taxTypeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Charge type is required");
        }
        String trimmed = taxTypeId.trim();
        if (!destinationChargeTypeRepository.existsById(trimmed)) {
            throw new IllegalArgumentException("Destination charge type not found: " + trimmed);
        }
        return trimmed;
    }

    private Country resolveCountry(Long countryId) {
        if (countryId == null) {
            throw new IllegalArgumentException("Country is required");
        }
        return countryRepository.findById(countryId)
                .orElseThrow(() -> new IllegalArgumentException("Country not found: " + countryId));
    }

    private void hydrateHsCodes(DestinationCharge charge) {
        if (charge == null) {
            return;
        }
        if (charge.getHsCodes() == null) {
            charge.setHsCodes(new LinkedHashSet<>());
        }
        if (charge.isAppliesToAllHsCodes()) {
            charge.getHsCodes().clear();
            return;
        }

        Set<HsCode> resolved = charge.getHsCodes().stream().filter(Objects::nonNull).map(hs -> hs.getHsCode())
                .map(code -> code == null ? null : code.trim()).filter(code -> code != null && !code.isEmpty())
                .map(code -> hsCodeRepository.findByHsCode(code)
                        .orElseThrow(() -> new IllegalArgumentException("Invalid HS Code: " + code)))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        charge.setAppliesToAllHsCodes(false);
        charge.setHsCodes(resolved);
    }
}
