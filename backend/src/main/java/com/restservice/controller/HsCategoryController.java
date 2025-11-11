package com.restservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restservice.model.HsCategory;
import com.restservice.service.HsCategoryService;

record HsCategoryDTO(String catCode, String description) {
};

@RestController
@RequestMapping("/hscategories")
@Tag(name = "HS Categories", description = "Lookup HS categories")
public class HsCategoryController {

    private static HsCategoryDTO toDTO(HsCategory x) {
        return new HsCategoryDTO(x.getHsCatCode(), x.getDescription());
    }

    private HsCategoryService HsCategoryService;

    public HsCategoryController(HsCategoryService hsCategoryService) {
        this.HsCategoryService = hsCategoryService;
    }

    @GetMapping("/public")
    @Operation(summary = "List HS categories")
    public ResponseEntity<List<HsCategoryDTO>> getAllHsCategories() {
        return ResponseEntity.ok(HsCategoryService.getAll().stream().map(x -> toDTO(x)).collect(Collectors.toList()));
    }

    @GetMapping("/public/{hscatcode}")
    @Operation(summary = "Get an HS category by code")
    public ResponseEntity<HsCategoryDTO> getCountryById(@PathVariable String hscatcode) {
        HsCategory hsCategory = HsCategoryService.getById(hscatcode);
        if (hsCategory == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(toDTO(hsCategory));
    }
}
