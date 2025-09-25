package com.restservice.repository;

import com.restservice.model.Country;
import com.restservice.model.HsCode;
import com.restservice.model.Tariff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TariffRepository extends JpaRepository<Tariff, Integer> {
    List<Tariff> findByHsCode(HsCode hsCode);
    List<Tariff> findByDestinationCountry(Country destinationCountry);
    List<Tariff> findByOriginCountry(Country originCountry);
    List<Tariff> findByHsCodeAndDestinationCountry(HsCode hsCode, Country destinationCountry);
    List<Tariff> findByHsCodeAndOriginCountryAndDestinationCountry(HsCode hsCode, Country originCountry, Country destinationCountry);

    // Convenience methods for finding by string codes and IDs
    @Query("SELECT t FROM Tariff t WHERE t.hsCode.hsCode = :hsCode")
    List<Tariff> findByHsCodeString(@Param("hsCode") String hsCode);

    @Query("SELECT t FROM Tariff t WHERE t.destinationCountry.id = :destinationCountryId")
    List<Tariff> findByDestinationCountryId(@Param("destinationCountryId") Long destinationCountryId);

    @Query("SELECT t FROM Tariff t WHERE t.originCountry.id = :originCountryId")
    List<Tariff> findByOriginCountryId(@Param("originCountryId") Long originCountryId);

    @Query("SELECT t FROM Tariff t WHERE t.hsCode.hsCode = :hsCode AND t.destinationCountry.id = :destinationCountryId")
    List<Tariff> findByHsCodeStringAndDestinationCountryId(@Param("hsCode") String hsCode,
                                                          @Param("destinationCountryId") Long destinationCountryId);

    @Query("SELECT t FROM Tariff t WHERE t.startDate <= :currentDate AND (t.endDate IS NULL OR t.endDate >= :currentDate)")
    List<Tariff> findActiveTariffs(@Param("currentDate") LocalDateTime currentDate);

    @Query("SELECT t FROM Tariff t WHERE t.hsCode.hsCode = :hsCode AND t.destinationCountry.id = :destinationCountryId AND t.startDate <= :currentDate AND (t.endDate IS NULL OR t.endDate >= :currentDate)")
    List<Tariff> findActiveTariffsByHsCodeAndDestination(@Param("hsCode") String hsCode,
                                                        @Param("destinationCountryId") Long destinationCountryId,
                                                        @Param("currentDate") LocalDateTime currentDate);
}