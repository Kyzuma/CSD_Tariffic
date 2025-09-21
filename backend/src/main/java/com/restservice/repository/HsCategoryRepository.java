package com.restservice.repository;

import com.restservice.model.HsCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HsCategoryRepository extends JpaRepository<HsCategory, String> {
    Optional<HsCategory> findByHsCatCode(String hsCatCode);
    Optional<HsCategory> findByDescriptionContainingIgnoreCase(String description);
}