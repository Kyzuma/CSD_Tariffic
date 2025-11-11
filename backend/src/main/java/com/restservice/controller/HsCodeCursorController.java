package com.restservice.controller;

import com.restservice.model.HsCodeFlat;
import com.restservice.service.HsCodeCursorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hscodesflat")
@Tag(name = "HS Codes Cursor", description = "Cursor-based HS code listing")
public class HsCodeCursorController {

    private final HsCodeCursorService service;

    public HsCodeCursorController(HsCodeCursorService service) {
        this.service = service;
    }

    @GetMapping(value = "/public/cursor", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Retrieve HS codes in a cursor window")
    public ResponseEntity<Map<String, Object>> getByCursor(@RequestParam(required = false) String after,
            @RequestParam(defaultValue = "50") int size) {
        try {
            List<HsCodeFlat> items = service.getWindow(after, size);
            String next = items.isEmpty() ? null : items.get(items.size() - 1).getFullCode();
            return ResponseEntity.ok(Map.of("items", items, "next", next));
        } catch (NullPointerException npe) {
            // Treat NullPointerException as "no more items" or invalid cursor - return 404
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
