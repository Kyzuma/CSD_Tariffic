package com.restservice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.restservice.model.HsCategory;
import com.restservice.repository.HsCategoryRepository;

@Service
public class HsCategoryService {

    private HsCategoryRepository repo;

    public HsCategoryService(HsCategoryRepository repo) {
        this.repo = repo;
    }

    public HsCategory create(HsCategory hsCategory) {
        return repo.save(hsCategory);
    }

    public List<HsCategory> getAll() {
        return repo.findAll();
    }

    public HsCategory getById(String hscode) {
        return repo.findById(hscode).orElse(null);
    }
}
