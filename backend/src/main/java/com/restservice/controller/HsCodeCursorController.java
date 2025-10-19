package com.restservice.controller;

import java.util.List;
import java.util.Map;

import com.restservice.model.HsCodeFlat;
import com.restservice.service.HsCodeCursorService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hscodesflat")
public class HsCodeCursorController {

    private final HsCodeCursorService service;

    public HsCodeCursorController(HsCodeCursorService service) {
        this.service = service;
    }

    @GetMapping(value = "/public/cursor", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> getByCursor(@RequestParam(required = false) String after,
            @RequestParam(defaultValue = "50") int size) {

        List<HsCodeFlat> items = service.getWindow(after, size);
        String next = items.isEmpty() ? null : items.get(items.size() - 1).getFullCode();

        return Map.of("items", items, "next", next);
    }
}
