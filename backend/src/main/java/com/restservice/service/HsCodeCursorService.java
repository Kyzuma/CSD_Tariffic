package com.restservice.service;

import java.util.List;

import com.restservice.model.HsCodeFlat;
import com.restservice.repository.HsCodeFlatRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HsCodeCursorService {

    private final HsCodeFlatRepository repo;

    public HsCodeCursorService(HsCodeFlatRepository repo) {
        this.repo = repo;
    }

    /**
     * Return up to `size` rows strictly AFTER the cursor; if cursor is null/blank,
     * return first window.
     */
    public List<HsCodeFlat> getWindow(String after, int size) {
        int limit = Math.min(Math.max(size, 1), 200);
        var pageable = PageRequest.of(0, limit);

        if (after == null || after.isBlank()) {
            return repo.firstWindow(pageable);
        }
        return repo.nextWindow(after, pageable);
    }
}
