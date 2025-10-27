package com.restservice.repository;

import com.restservice.dto.TariffCategoryTrend;
import com.restservice.model.Country;
import com.restservice.model.HsCode;
import com.restservice.model.Tariff;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TariffRepository extends JpaRepository<Tariff, Integer> {
    List<Tariff> findByHsCode(HsCode hsCode);

    List<Tariff> findByDestinationCountry(Country destinationCountry);

    List<Tariff> findByOriginCountry(Country originCountry);

    List<Tariff> findByHsCodeAndDestinationCountry(HsCode hsCode, Country destinationCountry);

    List<Tariff> findByHsCodeAndOriginCountryAndDestinationCountry(HsCode hsCode, Country originCountry,
            Country destinationCountry);

    // Convenience methods for finding by string codes and IDs with JOIN FETCH
    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry "
            + "WHERE t.hsCode.hsCode = :hsCode")
    List<Tariff> findByHsCodeString(@Param("hsCode") String hsCode);

    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry "
            + "WHERE t.destinationCountry.id = :destinationCountryId")
    List<Tariff> findByDestinationCountryId(@Param("destinationCountryId") Long destinationCountryId);

    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry "
            + "WHERE t.originCountry.id = :originCountryId")
    List<Tariff> findByOriginCountryId(@Param("originCountryId") Long originCountryId);

    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry "
            + "WHERE t.hsCode.hsCode = :hsCode AND t.destinationCountry.id = :destinationCountryId")
    List<Tariff> findByHsCodeStringAndDestinationCountryId(@Param("hsCode") String hsCode,
            @Param("destinationCountryId") Long destinationCountryId);

    @Query("SELECT DISTINCT t FROM Tariff t " + "LEFT JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "LEFT JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry "
            + "WHERE (:cursor IS NULL OR t.tariffId > :cursor) ORDER BY t.tariffId ASC")
    List<Tariff> findPageAfter(@Param("cursor") Integer cursor, Pageable pageable);

    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry "
            + "WHERE t.startDate <= :currentDate AND (t.endDate IS NULL OR t.endDate >= :currentDate)")
    List<Tariff> findActiveTariffs(@Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry "
            + "WHERE t.hsCode.hsCode = :hsCode AND t.destinationCountry.id = :destinationCountryId "
            + "AND t.startDate <= :currentDate AND (t.endDate IS NULL OR t.endDate >= :currentDate)")
    List<Tariff> findActiveTariffsByHsCodeAndDestination(@Param("hsCode") String hsCode,
            @Param("destinationCountryId") Long destinationCountryId, @Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry "
            + "WHERE t.hsCode.hsCode = :hsCode "
            + "AND t.startDate <= :currentDate AND (t.endDate IS NULL OR t.endDate >= :currentDate)")
    List<Tariff> findActiveTariffsByHsCode(@Param("hsCode") String hsCode,
            @Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "JOIN FETCH t.originCountry " + "WHERE t.hsCode.hsCode = :hsCode "
            + "AND t.originCountry.isocode = :originIso " + "AND t.destinationCountry.isocode = :destinationIso")
    List<Tariff> findByHsCodeAndOriginIsoAndDestinationIso(@Param("hsCode") String hsCode,
            @Param("originIso") String originIso, @Param("destinationIso") String destinationIso);

    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry " + "ORDER BY t.rate ASC")
    List<Tariff> findAllOrderByRateAsc();

    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry " + "ORDER BY t.rate DESC")
    List<Tariff> findAllOrderByRateDesc();

    @Query("SELECT COUNT(t) FROM Tariff t")
    long countTariffs();

    @Query("SELECT COUNT(t) FROM Tariff t WHERE t.startDate <= :currentDate AND (t.endDate IS NULL OR t.endDate >= :currentDate)")
    long countActiveTariffs(@Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT COUNT(DISTINCT t.originCountry.isocode) FROM Tariff t WHERE t.originCountry IS NOT NULL")
    long countOriginMarkets();

    @Query("SELECT COUNT(DISTINCT t.destinationCountry.isocode) FROM Tariff t WHERE t.destinationCountry IS NOT NULL")
    long countDestinationMarkets();

    @Query("SELECT MAX(t.startDate) FROM Tariff t")
    LocalDateTime findLatestStartDate();

    @Query("SELECT new com.restservice.dto.TariffCategoryTrend(cat.hsCatCode, cat.description, COUNT(t), AVG(t.rate)) "
            + "FROM Tariff t " + "JOIN t.hsCode hc " + "JOIN hc.hsHeading hh " + "JOIN hh.hsCategory cat "
            + "GROUP BY cat.hsCatCode, cat.description " + "ORDER BY COUNT(t) DESC")
    List<TariffCategoryTrend> findCategoryTrends();

    List<Tariff> findTop5ByOrderByStartDateDesc();

    List<Tariff> findTop5ByEndDateAfterOrderByEndDateAsc(LocalDateTime currentDate);

    @Query("SELECT t FROM Tariff t " + "JOIN FETCH t.hsCode h " + "LEFT JOIN FETCH h.hsHeading "
            + "JOIN FETCH t.destinationCountry " + "LEFT JOIN FETCH t.originCountry "
            + "WHERE DATE(t.startDate) = DATE(:today)")
    List<Tariff> findByStartDateToday(@Param("today") LocalDateTime today);

}
