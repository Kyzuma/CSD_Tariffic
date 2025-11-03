package com.restservice.controller;

import com.restservice.model.UserSavedTariffs;
import com.restservice.service.UserSavedTariffsService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.util.StringUtils;

@RestController
@RequestMapping(path = "/usersavedtariffs")
@Validated
public class UserSavedTariffsController {

    private final UserSavedTariffsService service;

    public UserSavedTariffsController(UserSavedTariffsService service) {
        this.service = service;
    }

    public record UserSavedTariffsDTO(Integer id, String tariffName, BigDecimal productPrice, BigDecimal importPrice,
            String hsCode, String originCountry, String originCountryIso, String destinationCountry,
            String destinationCountryIso, BigDecimal rate) {
        static UserSavedTariffsDTO from(UserSavedTariffs ust) {
            String hsCodeLabel = StringUtils.hasText(ust.getHsCodeLabel()) ? ust.getHsCodeLabel() : "All HS codes";
            String originCountry = StringUtils.hasText(ust.getOriginCountryName()) ? ust.getOriginCountryName() : "";
            String originIso = StringUtils.hasText(ust.getOriginCountryIso()) ? ust.getOriginCountryIso() : "";
            String destinationCountry = StringUtils.hasText(ust.getDestinationCountryName())
                    ? ust.getDestinationCountryName()
                    : "";
            String destinationIso = StringUtils.hasText(ust.getDestinationCountryIso())
                    ? ust.getDestinationCountryIso()
                    : "";
            BigDecimal rate = ust.getTariffRate();
            return new UserSavedTariffsDTO(ust.getId(), ust.getTariffName(), ust.getProductPrice(),
                    ust.getImportPrice(), hsCodeLabel, originCountry, originIso, destinationCountry, destinationIso,
                    rate);
        }
    }

    @PostMapping
    public ResponseEntity<UserSavedTariffs> create(@Valid @RequestBody UserSavedTariffs body) {
        System.out.println("Received UserSavedTariffs: " + body);
        UserSavedTariffs created = service.create(body);
        return ResponseEntity.status(201).body(created);
    }

    // GET by primary key
    @GetMapping("/{id}")
    public ResponseEntity<UserSavedTariffsDTO> getById(@Valid @PathVariable Integer id) {
        Optional<UserSavedTariffs> found = Optional.ofNullable(service.getById(id));
        return found.map(ust -> ResponseEntity.ok(UserSavedTariffsDTO.from(ust)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // GET by user uuid (query param) — avoids path ambiguity
    @GetMapping
    public ResponseEntity<List<UserSavedTariffsDTO>> listByUser(@Valid @RequestParam String uuid) {
        List<UserSavedTariffsDTO> found = service.getByUUID(uuid).stream().map(UserSavedTariffsDTO::from).toList();
        return ResponseEntity.ok(found);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Valid @PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
