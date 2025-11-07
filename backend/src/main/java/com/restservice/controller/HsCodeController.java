package com.restservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.restservice.model.HsCode;
import com.restservice.service.HsCodeService;

@RestController
@RequestMapping("/hscodes")
@Tag(name = "HS Codes", description = "Lookup HS code information")
public class HsCodeController {

    public record HSCodeDTO(String hscode, String description, String heading, String category) {
        public static HSCodeDTO toDTO(HsCode x) {
            String headingDesc = null;
            String categoryDesc = null;
            if (x.getHsHeading() != null) {
                headingDesc = x.getHsHeading().getDescription();
                if (x.getHsHeading().getHsCategory() != null) {
                    categoryDesc = x.getHsHeading().getHsCategory().getDescription();
                }
            }
            return new HSCodeDTO(x.getHsCode(), x.getDescription(), headingDesc, categoryDesc);
        }
    };

    private HsCodeService hsCodeService;

    public HsCodeController(HsCodeService hsCodeService) {
        this.hsCodeService = hsCodeService;
    }

    @GetMapping("/public")
    @Operation(summary = "List HS codes")
    public ResponseEntity<List<HSCodeDTO>> getAllHSCodes() {
        return ResponseEntity.ok(hsCodeService.getAll().stream().map(HSCodeDTO::toDTO).collect(Collectors.toList()));
    }

    @GetMapping("/public/{hscode}")
    @Operation(summary = "Get HS code details by code")
    public ResponseEntity<HSCodeDTO> getHSCodeByHSCode(@PathVariable String hscode) {
        HsCode hsCodeEntity = hsCodeService.getById(hscode);
        if (hsCodeEntity == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(HSCodeDTO.toDTO(hsCodeEntity));
    }

    @GetMapping("/public/{hscat}/{hshead}")
    @Operation(summary = "List HS codes by category and heading")
    public ResponseEntity<List<HSCodeDTO>> getHSCodesByCatHead(@PathVariable String hscat,
            @PathVariable String hshead) {
        List<HsCode> codes = hsCodeService.getByHsCatCodeAndHsHeadCode(hscat, hshead);
        if (codes == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(codes.stream().map(HSCodeDTO::toDTO).collect(Collectors.toList()));
    }

    // Autocomplete endpoint
    @GetMapping("/public/search")
    @Operation(summary = "Search HS codes for autocomplete")
    public ResponseEntity<List<HSCodeDTO>> searchHSCodes(@RequestParam String query,
            @RequestParam(defaultValue = "10") int limit) {

        // Delegate to service to fetch top matches
        List<HsCode> matched = hsCodeService.searchTopMatches(query, limit);

        return ResponseEntity.ok(matched.stream().map(HSCodeDTO::toDTO).collect(Collectors.toList()));
    }

    @GetMapping("/public/chapter/85")
    @Operation(summary = "List HS codes by chapter code")
    public ResponseEntity<List<HSCodeDTO>> getByChapter() {
        return ResponseEntity.ok(hsCodeService.getChapter85());
    }
}
