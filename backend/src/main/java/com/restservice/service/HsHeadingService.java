package com.restservice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.restservice.model.HsHeading;
import com.restservice.repository.HsCategoryRepository;
import com.restservice.repository.HsHeadingRepository;

@Service
public class HsHeadingService {

  private HsHeadingRepository repo;

  public HsHeadingService(HsHeadingRepository repo) {
    this.repo = repo;
  }

  public HsHeading create(HsHeading hsHeading) {
    return repo.save(hsHeading);
  }

  public List<HsHeading> getAll() {
    return repo.findAll();
  }

  public List<HsHeading> getByHsCatCode(String hsCatCode) {
    return repo.findByHsCatCode(hsCatCode);
  }

  public HsHeading getById(String hsCatCode, String hsHeadCode) {
    return repo.findByHsCatCodeAndHsHeadCode(hsCatCode, hsHeadCode).orElse(null);
  }
}
