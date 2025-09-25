package com.restservice.repository;

import com.restservice.model.HsCategory;
import com.restservice.model.HsHeading;
import com.restservice.model.HsHeadingId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HsHeadingRepository extends JpaRepository<HsHeading, HsHeadingId> {
    List<HsHeading> findByHsCategory(HsCategory hsCategory);

    List<HsHeading> findByHsCatCode(String hsCatCode);

    Optional<HsHeading> findByHsCatCodeAndHsHeadCode(String hsCatCode, String hsHeadCode);

    List<HsHeading> findByDescriptionContainingIgnoreCase(String description);
}
