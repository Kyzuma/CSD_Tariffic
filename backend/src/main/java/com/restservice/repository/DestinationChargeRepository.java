package com.restservice.repository;

import com.restservice.model.DestinationCharge;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DestinationChargeRepository extends JpaRepository<DestinationCharge, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE DestinationCharge d SET d.taxType = :newType WHERE d.taxType = :oldType")
    int updateType(@Param("oldType") String oldType, @Param("newType") String newType);

    @Query("""
            SELECT DISTINCT d FROM DestinationCharge d
            LEFT JOIN FETCH d.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH d.country c
            WHERE (:destinationIso IS NULL OR (c IS NOT NULL AND UPPER(c.isocode) = UPPER(:destinationIso)))
              AND (d.appliesToAllHsCodes = TRUE OR (:hsCode IS NOT NULL AND h.hsCode = :hsCode))
            """)
    List<DestinationCharge> findByHsCodeAndDestinationIso(@Param("hsCode") String hsCode,
            @Param("destinationIso") String destinationIso);

    @Query("""
            SELECT d FROM DestinationCharge d
            WHERE UPPER(d.taxType) = UPPER(:taxType)
              AND ((:countryId IS NULL AND d.country IS NULL) OR (:countryId IS NOT NULL AND d.country.id = :countryId))
            """)
    List<DestinationCharge> findByTaxTypeAndCountry(@Param("taxType") String taxType,
            @Param("countryId") Long countryId);
}
