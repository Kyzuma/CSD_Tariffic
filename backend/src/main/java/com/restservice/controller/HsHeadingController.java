package com.restservice.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restservice.model.HsHeading;
import com.restservice.service.HsHeadingService;

@RestController
@RequestMapping("/hsheadings")
public class HsHeadingController {

    public record HsHeadingDTO(String hsCatCode, String hsHeadCode, String description) {
        public static HsHeadingDTO toDTO(HsHeading x) {
            return new HsHeadingDTO(x.getHsCatCode(), x.getHsHeadCode(), x.getDescription());
        }
    };

    private HsHeadingService hsHeadingService;

    public HsHeadingController(HsHeadingService hsHeadingService) {
        this.hsHeadingService = hsHeadingService;
    }

    @GetMapping("/public")
    public ResponseEntity<List<HsHeadingDTO>> getAllHsHeadings() {
        return ResponseEntity
                .ok(hsHeadingService.getAll().stream().map(HsHeadingDTO::toDTO).collect(Collectors.toList()));
    }

    @GetMapping("/public/{hscat}")
    public ResponseEntity<List<HsHeadingDTO>> getAllHsHeadingsByHsCat(@PathVariable String hscat) {
        List<HsHeading> hsHeadings = hsHeadingService.getByHsCatCode(hscat);
        if (hsHeadings == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(hsHeadings.stream().map(HsHeadingDTO::toDTO).collect(Collectors.toList()));
    }

    @GetMapping("/public/{hscat}/{hshead}")
    public ResponseEntity<HsHeadingDTO> getHsHeadingById(@PathVariable String hscat, @PathVariable String hshead) {
        HsHeading hsHeading = hsHeadingService.getById(hscat, hshead);
        if (hsHeading == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(HsHeadingDTO.toDTO(hsHeading));
    }
}
