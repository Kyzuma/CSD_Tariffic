package com.restservice.controller;

import com.restservice.service.BilateralTradeTermTypeService;
import com.restservice.service.DestinationChargeTypeService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/admin")
public class AdminTypeController {

    private final BilateralTradeTermTypeService tradeTermTypeService;
    private final DestinationChargeTypeService destinationChargeTypeService;

    public AdminTypeController(BilateralTradeTermTypeService tradeTermTypeService,
            DestinationChargeTypeService destinationChargeTypeService) {
        this.tradeTermTypeService = tradeTermTypeService;
        this.destinationChargeTypeService = destinationChargeTypeService;
    }

    public record TypeRequest(String type) {
    }

    @GetMapping("/trade-term-types")
    public List<String> getTradeTermTypes() {
        return tradeTermTypeService.findAll();
    }

    @PostMapping("/trade-term-types")
    public ResponseEntity<String> createTradeTermType(@RequestBody TypeRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(tradeTermTypeService.create(request.type()).getType());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @PutMapping("/trade-term-types/{type}")
    public ResponseEntity<Void> renameTradeTermType(@PathVariable("type") String current,
            @RequestBody TypeRequest request) {
        try {
            tradeTermTypeService.rename(current, request.type());
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @GetMapping("/destination-charge-types")
    public List<String> getDestinationChargeTypes() {
        return destinationChargeTypeService.findAll();
    }

    @PostMapping("/destination-charge-types")
    public ResponseEntity<String> createDestinationChargeType(@RequestBody TypeRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(destinationChargeTypeService.create(request.type()).getType());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @PutMapping("/destination-charge-types/{type}")
    public ResponseEntity<Void> renameDestinationChargeType(@PathVariable("type") String current,
            @RequestBody TypeRequest request) {
        try {
            destinationChargeTypeService.rename(current, request.type());
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }
}
