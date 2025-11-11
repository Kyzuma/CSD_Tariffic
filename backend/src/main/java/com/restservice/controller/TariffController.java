package com.restservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.Comparator;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.restservice.controller.HsCodeController.HSCodeDTO;
import com.restservice.dto.TariffInsightsResponse;
import com.restservice.model.Country;
import com.restservice.model.HsCode;
import com.restservice.model.Tariff;
import com.restservice.repository.CountryRepository;
import com.restservice.repository.HsCodeRepository;
import com.restservice.service.TariffService;
import com.restservice.service.TariffService.CursorPage;

@RestController
@RequestMapping("/tariffs")
@Tag(name = "Tariffs", description = "Manage tariff rules and insights")
public class TariffController {
    private final TariffService tariffService;
    private final HsCodeRepository hsCodeRepository;
    private final CountryRepository countryRepository;

    public TariffController(TariffService tariffService, HsCodeRepository hsCodeRepository,
            CountryRepository countryRepository) {
        this.tariffService = tariffService;
        this.hsCodeRepository = hsCodeRepository;
        this.countryRepository = countryRepository;
    }

    // DTOs as inner records
    public record TariffDTO(Integer id, Double rate, String description, LocalDateTime startDate, LocalDateTime endDate,
            Boolean appliesToAllHsCodes, HSCodeDTO hsCode, List<HSCodeDTO> hsCodes, String type, Country originCountry,
            Country destinationCountry) {
        public static TariffDTO from(Tariff t) {
            List<HSCodeDTO> mappedHsCodes = t.getHsCodes() == null
                    ? List.of()
                    : t.getHsCodes().stream().map(HSCodeDTO::toDTO).sorted(Comparator.comparing(HSCodeDTO::hscode))
                            .toList();
            HSCodeDTO primary = mappedHsCodes.isEmpty() ? null : mappedHsCodes.get(0);
            return new TariffDTO(t.getTariffId(), t.getRate() != null ? t.getRate().doubleValue() : null,
                    t.getDescription(), t.getStartDate(), t.getEndDate(), t.isAppliesToAllHsCodes(), primary,
                    mappedHsCodes, t.getType(), t.getOriginCountry() != null ? t.getOriginCountry() : null,
                    t.getDestinationCountry() != null ? t.getDestinationCountry() : null);
        }
    }

    public record ErrorResponse(String code, String message) {
    }

    public record ConflictResponse(String code, String message, List<TariffDTO> oldTariffs) {
    }

    public record TariffPageResponse(List<TariffDTO> items, Integer nextCursor, boolean hasMore) {
    }

    // Helper method to convert TariffDTO to Tariff entity
    private Tariff fromDTO(TariffDTO dto) {
        Tariff tariff = new Tariff();
        tariff.setRate(dto.rate() != null ? java.math.BigDecimal.valueOf(dto.rate()) : null);
        tariff.setDescription(dto.description());
        tariff.setStartDate(dto.startDate());
        tariff.setEndDate(dto.endDate());
        tariff.setType(dto.type());
        tariff.setAppliesToAllHsCodes(Boolean.TRUE.equals(dto.appliesToAllHsCodes()));

        Set<HsCode> resolvedHsCodes = new LinkedHashSet<>();
        if (dto.hsCodes() != null && !dto.hsCodes().isEmpty()) {
            for (HSCodeDTO codeDTO : dto.hsCodes()) {
                if (codeDTO == null || codeDTO.hscode() == null || codeDTO.hscode().isBlank()) {
                    continue;
                }
                HsCode hs = hsCodeRepository.findByHsCode(codeDTO.hscode())
                        .orElseThrow(() -> new IllegalArgumentException("Invalid HS Code: " + codeDTO.hscode()));
                resolvedHsCodes.add(hs);
            }
        } else if (dto.hsCode() != null && dto.hsCode().hscode() != null && !dto.hsCode().hscode().isBlank()) {
            HsCode hs = hsCodeRepository.findByHsCode(dto.hsCode().hscode())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid HS Code: " + dto.hsCode().hscode()));
            resolvedHsCodes.add(hs);
        }

        if (tariff.isAppliesToAllHsCodes()) {
            tariff.getHsCodes().clear();
        } else {
            if (resolvedHsCodes.isEmpty()) {
                throw new IllegalArgumentException(
                        "At least one HS code must be provided when appliesToAllHsCodes is false.");
            }
            tariff.setHsCodes(resolvedHsCodes);
        }

        if (dto.originCountry() != null) {
            Country origin = countryRepository.findByIsocode(dto.originCountry().getIsocode())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid origin country: " + dto.originCountry()));
            tariff.setOriginCountry(origin);
        }

        if (dto.destinationCountry() != null) {
            Country dest = countryRepository.findByIsocode(dto.destinationCountry().getIsocode()).orElseThrow(
                    () -> new IllegalArgumentException("Invalid destination country: " + dto.destinationCountry()));
            tariff.setDestinationCountry(dest);
        }

        return tariff;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a tariff entry, optionally confirming conflicts")
    public ResponseEntity<?> createTariff(@RequestBody TariffDTO dto,
            @RequestParam(defaultValue = "false") boolean confirm) {
        try {
            Tariff newTariff = fromDTO(dto);
            List<Tariff> conflicts = tariffService.findActiveConflicts(newTariff);

            if (!conflicts.isEmpty() && !confirm) {
                LocalDateTime earliestStart = conflicts.stream().map(Tariff::getStartDate).filter(Objects::nonNull)
                        .min(LocalDateTime::compareTo).orElse(null);
                if (earliestStart != null && newTariff.getStartDate() != null
                        && newTariff.getStartDate().isBefore(earliestStart)) {
                    return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_DATA",
                            "New start date cannot be earlier than existing tariff start date: " + earliestStart));
                }

                String message;
                if (conflicts.size() == 1) {
                    message = "An active tariff exists for the selected HS codes. Create another entry?";
                } else {
                    message = conflicts.size()
                            + " active tariffs exist for the selected HS codes. Create another entry?";
                }

                List<TariffDTO> conflictDtos = conflicts.stream().map(TariffDTO::from).collect(Collectors.toList());

                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ConflictResponse("CONFLICT_TARIFF", message, conflictDtos));
            }
            Tariff created = tariffService.createWithHistory(newTariff, confirm);
            return ResponseEntity.status(HttpStatus.CREATED).body(TariffDTO.from(created));

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_DATA", e.getMessage()));
        }
    }

    public ResponseEntity<TariffDTO> createTariff(@RequestBody TariffDTO dto) {
        Tariff created = tariffService.create(fromDTO(dto));
        return ResponseEntity.ok(TariffDTO.from(created));
    }

    // Get all tariffs
    @GetMapping("/public")
    @Operation(summary = "List public tariffs with cursor pagination")
    public ResponseEntity<TariffPageResponse> getAllTariffs(@RequestParam(required = false) Integer cursor,
            @RequestParam(defaultValue = "100") Integer limit) {
        CursorPage<Tariff> page = tariffService.getPublicPage(cursor, limit);
        List<TariffDTO> dtos = page.items().stream().map(TariffDTO::from).collect(Collectors.toList());
        return ResponseEntity.ok(new TariffPageResponse(dtos, page.nextCursor(), page.hasMore()));
    }

    // Get tariff by ID --> DONE
    @GetMapping("/public/{id}")
    @Operation(summary = "Get a tariff by id")
    public ResponseEntity<TariffDTO> getTariffById(@PathVariable Integer id) {
        Tariff tariff = tariffService.getById(id);
        if (tariff == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(TariffDTO.from(tariff));
    }

    @GetMapping("/public/insights")
    @Operation(summary = "Get aggregated tariff insights")
    public ResponseEntity<TariffInsightsResponse> getTariffInsights() {
        return ResponseEntity.ok(tariffService.getInsights());
    }

    // Update tariffs
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a tariff")
    public ResponseEntity<TariffDTO> updateTariff(@PathVariable Integer id, @RequestBody TariffDTO dto) {
        Tariff updated = tariffService.update(id, fromDTO(dto));
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(TariffDTO.from(updated));
    }

    // Delete tariff
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a tariff")
    public ResponseEntity<Void> deleteTariff(@PathVariable Integer id) {
        tariffService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Get tariffs by HS code
    @GetMapping("/hs/{hsCode}")
    @Operation(summary = "List tariffs by HS code")
    public ResponseEntity<List<TariffDTO>> getByHsCode(@PathVariable String hsCode) {
        List<TariffDTO> dtos = tariffService.findByHsCodeString(hsCode).stream().map(TariffDTO::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // Get active tariffs
    @GetMapping("/active")
    @Operation(summary = "List active tariffs")
    public ResponseEntity<List<TariffDTO>> getActiveTariffs() {
        List<TariffDTO> dtos = tariffService.findActiveTariffs().stream().map(TariffDTO::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // Get active tariffs by HS code and destination country
    @GetMapping("/active/hs/{hsCode}/dest/{destinationCountryId}")
    @Operation(summary = "List active tariffs by HS code and destination")
    public ResponseEntity<List<TariffDTO>> getActiveTariffsByHsCodeAndDestination(@PathVariable String hsCode,
            @PathVariable Long destinationCountryId) {
        List<TariffDTO> dtos = tariffService.findActiveTariffsByHsCodeAndDestination(hsCode, destinationCountryId)
                .stream().map(TariffDTO::from).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // Get active tariffs by HS code
    @GetMapping("/public/active/hs/{hsCode}")
    @Operation(summary = "List public active tariffs by HS code")
    public ResponseEntity<List<TariffDTO>> getActiveTariffsByHsCodeAndDestination(@PathVariable String hsCode) {
        List<TariffDTO> dtos = tariffService.findActiveTariffsByHsCode(hsCode).stream().map(TariffDTO::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/sorted")
    @Operation(summary = "List tariffs sorted by rate")
    public ResponseEntity<List<TariffDTO>> getTariffsSorted(@RequestParam(defaultValue = "asc") String order) { // desc
                                                                                                                // or
                                                                                                                // asc

        List<TariffDTO> dtos = tariffService.getAllSortedByRate(order).stream().map(TariffDTO::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

}
