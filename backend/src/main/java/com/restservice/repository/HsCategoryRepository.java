package com.restservice.repository;

import com.restservice.model.HsCategory;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HsCategoryRepository extends JpaRepository<HsCategory, String> {
    Optional<HsCategory> findByHsCatCode(String hsCatCode);

    Optional<HsCategory> findByDescriptionContainingIgnoreCase(String description);
}
