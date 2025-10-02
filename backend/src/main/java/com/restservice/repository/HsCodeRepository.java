package com.restservice.repository;

import com.restservice.model.HsCode;
import com.restservice.model.HsHeading;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;

public interface HsCodeRepository extends JpaRepository<HsCode, String> {
    @Query("SELECT c FROM HsCode c " + "LEFT JOIN FETCH c.hsHeading h " + "LEFT JOIN FETCH h.hsCategory "
            + "WHERE c.hsCode = :hsCode " + "AND c.hsHeading.hsCatCode = c.hsHeading.hsCatCode "
            + "AND c.hsHeading.hsHeadCode = c.hsHeading.hsHeadCode")
    Optional<HsCode> findByHsCode(String hsCode);

    List<HsCode> findByHsHeading(HsHeading hsHeading);

    List<HsCode> findByDescriptionContainingIgnoreCase(String description);

    // Convenience methods for finding by string codes
    @Query("SELECT h FROM HsCode h " + "WHERE h.hsHeading.hsCatCode = :hsCatCode")
    List<HsCode> findByHsCatCode(@Param("hsCatCode") String hsCatCode);

    @Query("SELECT h FROM HsCode h WHERE h.hsHeading.hsCatCode = :hsCatCode AND h.hsHeading.hsHeadCode = :hsHeadCode")
    List<HsCode> findByHsCatCodeAndHsHeadCode(@Param("hsCatCode") String hsCatCode,
            @Param("hsHeadCode") String hsHeadCode);

    @Query("SELECT h FROM HsCode h WHERE h.hsHeading.hsCatCode = :hsCatCode AND h.hsHeading.hsHeadCode = :hsHeadCode AND h.hsSubCode = :hsSubCode")
    Optional<HsCode> findByHsCatCodeAndHsHeadCodeAndHsSubCode(@Param("hsCatCode") String hsCatCode,
            @Param("hsHeadCode") String hsHeadCode, @Param("hsSubCode") String hsSubCode);

    @Query("SELECT h FROM HsCode h WHERE LOWER(h.hsCode) LIKE LOWER(CONCAT(:query, '%'))")
    List<HsCode> findByHsCodeContainingIgnoreCase(@Param("query") String query, Pageable pageable);
}
