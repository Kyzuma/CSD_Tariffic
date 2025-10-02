package com.restservice.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.restservice.controller.HsCodeController.HSCodeDTO;
import com.restservice.model.HsCode;
import com.restservice.repository.HsCodeRepository;

@Service
public class HsCodeService {

    private HsCodeRepository repo;

    public HsCodeService(HsCodeRepository repo) {
        this.repo = repo;
    }

    public HsCode create(HsCode hsCode) {
        return repo.save(hsCode);
    }

    public List<HsCode> getAll() {
        return repo.findAll();
    }

    public HsCode getById(String hscode) {
        return repo.findById(hscode).orElse(null);
    }

    public List<HsCode> getByHsCatCodeAndHsHeadCode(String hsCatCode, String hsHeadCode) {
        return repo.findByHsCatCodeAndHsHeadCode(hsCatCode, hsHeadCode);
    }

    public List<HsCode> searchTopMatches(String query, int limit) {
        return repo.findByHsCodeContainingIgnoreCase(query, PageRequest.of(0, limit));
    }
    public List<HSCodeDTO> getChapter85() {
        return repo.findByHsCatCode("85").stream().map(HSCodeDTO::toDTO).toList();
    }

}
