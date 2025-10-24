package com.restservice.controller;

import java.util.List;
import java.util.Map;

import com.restservice.model.HsCodeFlat;
import com.restservice.service.HsCodeCursorService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hscodesflat")
public class HsCodeCursorController {

    private final HsCodeCursorService service;

    public HsCodeCursorController(HsCodeCursorService service) {
        this.service = service;
    }

    @GetMapping(value = "/public/cursor", produces = MediaType.APPLICATION_JSON_VALUE)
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
