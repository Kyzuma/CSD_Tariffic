package com.restservice.repository;

import com.restservice.model.Tax;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TaxRepository extends JpaRepository<Tax, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Tax t SET t.taxType = :newType WHERE t.taxType = :oldType")
    int updateType(@Param("oldType") String oldType, @Param("newType") String newType);

    @Query("""
            SELECT DISTINCT d FROM Tax d
            LEFT JOIN FETCH d.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH d.country c
            WHERE (:destinationIso IS NULL OR (c IS NOT NULL AND UPPER(c.isocode) = UPPER(:destinationIso)))
              AND (d.appliesToAllHsCodes = TRUE OR (:hsCode IS NOT NULL AND h.hsCode = :hsCode))
            """)
    List<Tax> findByHsCodeAndDestinationIso(@Param("hsCode") String hsCode,
            @Param("destinationIso") String destinationIso);
}
