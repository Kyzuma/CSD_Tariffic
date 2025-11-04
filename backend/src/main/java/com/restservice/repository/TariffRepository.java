package com.restservice.repository;

import com.restservice.dto.TariffCategoryTrend;
import com.restservice.model.Tariff;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TariffRepository extends JpaRepository<Tariff, Integer> {

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE (:cursor IS NULL OR t.tariffId > :cursor)
            ORDER BY t.tariffId ASC
            """)
    List<Tariff> findPageAfter(@Param("cursor") Integer cursor, Pageable pageable);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE (h.hsCode = :hsCode OR t.appliesToAllHsCodes = TRUE)
            """)
    List<Tariff> findByHsCodeIncludingUniversal(@Param("hsCode") String hsCode);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE t.destinationCountry.id = :destinationCountryId
            """)
    List<Tariff> findByDestinationCountryId(@Param("destinationCountryId") Long destinationCountryId);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE t.originCountry.id = :originCountryId
            """)
    List<Tariff> findByOriginCountryId(@Param("originCountryId") Long originCountryId);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE (h.hsCode = :hsCode OR t.appliesToAllHsCodes = TRUE)
              AND t.destinationCountry.id = :destinationCountryId
            """)
    List<Tariff> findByHsCodeAndDestinationCountryId(@Param("hsCode") String hsCode,
            @Param("destinationCountryId") Long destinationCountryId);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE t.startDate <= :currentDate
              AND (t.endDate IS NULL OR t.endDate >= :currentDate)
            """)
    List<Tariff> findActiveTariffs(@Param("currentDate") LocalDateTime currentDate);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE (h.hsCode = :hsCode OR t.appliesToAllHsCodes = TRUE)
              AND t.destinationCountry.id = :destinationCountryId
              AND t.startDate <= :currentDate
              AND (t.endDate IS NULL OR t.endDate >= :currentDate)
            """)
    List<Tariff> findActiveTariffsByHsCodeAndDestination(@Param("hsCode") String hsCode,
            @Param("destinationCountryId") Long destinationCountryId, @Param("currentDate") LocalDateTime currentDate);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE (h.hsCode = :hsCode OR t.appliesToAllHsCodes = TRUE)
              AND t.startDate <= :currentDate
              AND (t.endDate IS NULL OR t.endDate >= :currentDate)
            """)
    List<Tariff> findActiveTariffsByHsCode(@Param("hsCode") String hsCode,
            @Param("currentDate") LocalDateTime currentDate);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE t.originCountry.isocode = :originIso
              AND t.destinationCountry.isocode = :destinationIso
            """)
    List<Tariff> findByOriginIsoAndDestinationIso(@Param("originIso") String originIso,
            @Param("destinationIso") String destinationIso);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            ORDER BY t.rate ASC
            """)
    List<Tariff> findAllOrderByRateAsc();

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            ORDER BY t.rate DESC
            """)
    List<Tariff> findAllOrderByRateDesc();

    @Query("""
            SELECT COUNT(t) FROM Tariff t
            """)
    long countTariffs();

    @Query("""
            SELECT COUNT(t) FROM Tariff t
            WHERE t.startDate <= :currentDate AND (t.endDate IS NULL OR t.endDate >= :currentDate)
            """)
    long countActiveTariffs(@Param("currentDate") LocalDateTime currentDate);

    @Query("""
            SELECT COUNT(DISTINCT t.originCountry.isocode) FROM Tariff t
            WHERE t.originCountry IS NOT NULL
            """)
    long countOriginMarkets();

    @Query("""
            SELECT COUNT(DISTINCT t.destinationCountry.isocode) FROM Tariff t
            WHERE t.destinationCountry IS NOT NULL
            """)
    long countDestinationMarkets();

    @Query("""
            SELECT MAX(t.startDate) FROM Tariff t
            """)
    LocalDateTime findLatestStartDate();

    @Query("""
            SELECT new com.restservice.dto.TariffCategoryTrend(cat.hsCatCode, cat.description, COUNT(DISTINCT t), AVG(t.rate))
            FROM Tariff t
            LEFT JOIN t.hsCodes hc
            LEFT JOIN hc.hsHeading hh
            LEFT JOIN hh.hsCategory cat
            WHERE cat IS NOT NULL
            GROUP BY cat.hsCatCode, cat.description
            ORDER BY COUNT(DISTINCT t) DESC
            """)
    List<TariffCategoryTrend> findCategoryTrends();

    @EntityGraph(attributePaths = {"hsCodes", "hsCodes.hsHeading", "destinationCountry", "originCountry"})
    List<Tariff> findTop5ByOrderByStartDateDesc();

    @EntityGraph(attributePaths = {"hsCodes", "hsCodes.hsHeading", "destinationCountry", "originCountry"})
    List<Tariff> findTop5ByEndDateAfterOrderByEndDateAsc(LocalDateTime currentDate);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            JOIN FETCH t.destinationCountry
            LEFT JOIN FETCH t.originCountry
            WHERE FUNCTION('DATE', t.startDate) = FUNCTION('DATE', :today)
            """)
    List<Tariff> findByStartDateToday(@Param("today") LocalDateTime today);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            JOIN FETCH t.destinationCountry
            LEFT JOIN FETCH t.originCountry
            WHERE t.startDate >= :startDate
              AND t.startDate <= :maxStartDate
            """)
    List<Tariff> findByStartDateBetween(@Param("startDate") LocalDateTime startDate,
                                        @Param("maxStartDate") LocalDateTime maxStartDate);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Tariff t SET t.type = :newType WHERE t.type = :oldType")
    int updateType(@Param("oldType") String oldType, @Param("newType") String newType);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE t.tariffId = :tariffId
            """)
    Optional<Tariff> findDetailedByTariffId(@Param("tariffId") Integer tariffId);

    @Query("""
            SELECT DISTINCT t FROM Tariff t
            LEFT JOIN FETCH t.hsCodes h
            LEFT JOIN FETCH h.hsHeading
            LEFT JOIN FETCH t.originCountry
            JOIN FETCH t.destinationCountry
            WHERE t.destinationCountry.isocode = :destinationIso
              AND (:originIso IS NULL OR t.originCountry.isocode = :originIso)
              AND t.startDate <= :currentDate
              AND (t.endDate IS NULL OR t.endDate >= :currentDate)
              AND (t.appliesToAllHsCodes = TRUE OR (:hsCode IS NOT NULL AND h.hsCode = :hsCode))
            """)
    List<Tariff> findActiveByRouteAndHs(@Param("originIso") String originIso,
            @Param("destinationIso") String destinationIso, @Param("hsCode") String hsCode,
            @Param("currentDate") LocalDateTime currentDate);
}
