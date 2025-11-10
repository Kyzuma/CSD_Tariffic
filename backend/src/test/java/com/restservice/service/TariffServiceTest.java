package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restservice.model.Country;
import com.restservice.model.HsCode;
import com.restservice.model.Tariff;
import com.restservice.repository.TariffRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("TariffService Unit Test")
class TariffServiceTest {
    @Mock
    private TariffRepository repo;

    @Mock
    private BilateralTradeTermTypeService tradeTermTypeService;

    @InjectMocks
    private TariffService service;
    private Tariff tariffA;
    private Tariff tariffB;
    private Country origin;
    private Country dest;

    @BeforeEach
    void setup() {
        origin = new Country();
        origin.setId(1L);
        origin.setName("countryA");
        origin.setIsocode("CA1");

        dest = new Country();
        dest.setId(2L);
        dest.setName("countryB");
        dest.setIsocode("CA2");

        tariffA = new Tariff();
        tariffA.setTariffId(1);
        tariffA.setDescription("tariffA");
        tariffA.setRate(BigDecimal.valueOf(1.5));
        tariffA.setStartDate(LocalDateTime.now().minusDays(1));
        tariffA.setEndDate(LocalDateTime.now().plusDays(5));
        tariffA.setOriginCountry(origin);
        tariffA.setDestinationCountry(dest);
        tariffA.setType("tariffA");

        tariffB = new Tariff();
        tariffB.setTariffId(2);
        tariffB.setDescription("tariffB");
        tariffB.setRate(BigDecimal.valueOf(3));
        tariffB.setStartDate(LocalDateTime.now().minusDays(2));
        tariffB.setEndDate(LocalDateTime.now().plusDays(10));
        tariffB.setOriginCountry(origin);
        tariffB.setDestinationCountry(dest);
        tariffB.setType("tariffB");
    }

    @Test
    @DisplayName("Should return List of Tariff")
    void shouldReturnListOfTariff() {
        when(repo.findAll()).thenReturn(java.util.List.of(tariffA));

        List<Tariff> resultTariffList = service.getAll();

        assertEquals(1, resultTariffList.size());
        assertEquals("tariffA", resultTariffList.get(0).getDescription());
        assertEquals(BigDecimal.valueOf(1.5), resultTariffList.get(0).getRate());
        assertEquals("CA2", resultTariffList.get(0).getDestinationCountry().getIsocode());
        verify(repo).findAll();
    }

    @Test
    @DisplayName("Should return tariff when found by ID")
    void shouldReturnTariffById() {
        when(repo.findDetailedByTariffId(1)).thenReturn(java.util.Optional.of(tariffA));

        Tariff resultTariff = service.getById(1);

        assertNotNull(resultTariff);
        assertEquals("tariffA", resultTariff.getDescription());
        verify(repo).findDetailedByTariffId(1);
    }

    @Test
    @DisplayName("Should return tariff when found by ID")
    void shouldReturnNullIfNoIdFound() {
        when(repo.findDetailedByTariffId(1)).thenReturn(java.util.Optional.empty());

        Tariff resultTariff = service.getById(1);

        assertNull(resultTariff);
        verify(repo).findDetailedByTariffId(1);
    }

    @Test
    @DisplayName("Should return list of tariff when destination is valid")
    void shouldCallFindActiveByRouteAndHs() {
        when(repo.findActiveByRouteAndHs(any(), any(), any(), any())).thenReturn(List.of(tariffA, tariffB));

        List<Tariff> result = service.findActiveByRouteAndHs("CA1", "CA2", "1234");

        assertEquals(2, result.size());
        verify(repo).findActiveByRouteAndHs(eq("CA1"), eq("CA2"), eq("1234"), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("Should return empty list when destination is null/blank")
    void shouldReturnEmptyWhenDestinationMissing() {
        List<Tariff> r1 = service.findActiveByRouteAndHs("CA1", null, "1234");
        List<Tariff> r2 = service.findActiveByRouteAndHs("CA1", "   ", "1234");

        assertTrue(r1.isEmpty());
        assertTrue(r2.isEmpty());
        verify(repo, never()).findActiveByRouteAndHs(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should call delete by id")
    void shouldDeleteById() {
        doNothing().when(repo).deleteById(1);

        service.delete(1);

        verify(repo).deleteById(1);
    }

    @Test
    @DisplayName("Should return list of Tariff by Hs Code")
    void shouldFindByHsCodeString() {
        when(repo.findByHsCodeIncludingUniversal("1234")).thenReturn(List.of(tariffA, tariffB));

        List<Tariff> result = service.findByHsCodeString("1234");

        assertEquals(2, result.size());
        verify(repo).findByHsCodeIncludingUniversal("1234");

        verify(repo, times(1)).findByHsCodeIncludingUniversal(anyString());
    }

    @Test
    @DisplayName("Should return empty list if hsCode is null or blank")
    void shouldReturnEmptyWhenHsCodeIsBlankOrBlank() {
        List<Tariff> blankResult = service.findByHsCodeString("  ");
        List<Tariff> nullResult = service.findByHsCodeString(null);

        assertTrue(blankResult.isEmpty());
        assertTrue(nullResult.isEmpty());

        verify(repo, never()).findByHsCodeIncludingUniversal(any());
    }

    // @Test
    // @DisplayName("should return tariff that are active")
    // void shouldFindActiveTariffs() {
    // when(repo.findActiveTariffs(any())).thenReturn(List.of());

    // List<Tariff> result = service.findActiveTariffs();

    // assertEquals(1, result.size());
    // verify(repo).findActiveTariffs(any(LocalDateTime.class));
    // }

    @Test
    @DisplayName("Should Find By Start Date Today(NOW)")
    void shouldFindByStartDateToday() {
        when(repo.findByStartDateToday(any())).thenReturn(List.of(tariffA, tariffB));

        List<Tariff> result = service.findByStartDateToday();

        assertEquals(2, result.size());
        verify(repo).findByStartDateToday(any(LocalDateTime.class));
    }

    @Test
    @DisplayName("Should return empty if start or end date is null")
    void shouldReturnEmptyIfDatesNull() {
        List<Tariff> nullStartResult = service.findByStartDate(null, LocalDateTime.now());
        List<Tariff> nullEndResult = service.findByStartDate(LocalDateTime.now(), null);

        assertTrue(nullStartResult.isEmpty());
        assertTrue(nullEndResult.isEmpty());

        verify(repo, never()).findByStartDateBetween(any(), any());
    }

    @Test
    @DisplayName("Should return results when both dates are valid")
    void shouldReturnResultsWhenDatesValid() {
        LocalDateTime start = LocalDateTime.now().minusDays(3);
        LocalDateTime end = LocalDateTime.now().plusDays(7);

        Tariff tariff = new Tariff();
        when(repo.findByStartDateBetween(start, end)).thenReturn(List.of(tariff));

        List<Tariff> result = service.findByStartDate(start, end);

        assertEquals(1, result.size());
        assertSame(tariff, result.get(0));
        verify(repo).findByStartDateBetween(start, end);
    }

    @Test
    @DisplayName("Should return empty when hsCode or destination is null or destination.id is null")
    void shouldReturnEmptyWhenHsCodeOrDestinationInvalid() {
        HsCode hsCode = new HsCode();
        Country destination = new Country();

        List<Tariff> nullHsCodeResult = service.findByHsCodeAndDestinationCountry(null, destination);
        List<Tariff> nullDestinationResult = service.findByHsCodeAndDestinationCountry(hsCode, null);
        List<Tariff> nullDestinationIdResult = service.findByHsCodeAndDestinationCountry(hsCode, destination);

        assertTrue(nullHsCodeResult.isEmpty());
        assertTrue(nullDestinationResult.isEmpty());
        assertTrue(nullDestinationIdResult.isEmpty());

        verify(repo, never()).findByHsCodeAndDestinationCountryId(any(), any());
    }

    @Test
    @DisplayName("Should return results when hsCode and destination are valid")
    void shouldReturnResultsWhenHsCodeAndDestinationValid() {
        HsCode hsCode = new HsCode();
        hsCode.setHsCode("1234");
        when(repo.findByHsCodeAndDestinationCountryId("1234", dest.getId())).thenReturn(List.of(tariffA, tariffB));

        List<Tariff> result = service.findByHsCodeAndDestinationCountry(hsCode, dest);

        assertEquals(2, result.size());
        assertTrue(result.contains(tariffA));
        assertTrue(result.contains(tariffB));

        verify(repo).findByHsCodeAndDestinationCountryId("1234", dest.getId());
    }

    @Test
    @DisplayName("Should return empty when hsCode or destination is null or destination.id is null")
    void shouldReturnEmptyWhenHsCodeOrDestinationIDInvalid() {
        List<Tariff> nullHsCodeResult = service.findActiveTariffsByHsCodeAndDestination(null, dest.getId());
        List<Tariff> blankHsCodeResult = service.findActiveTariffsByHsCodeAndDestination("  ", dest.getId());
        List<Tariff> nullDestinationResult = service.findActiveTariffsByHsCodeAndDestination("1234", null);

        assertTrue(nullHsCodeResult.isEmpty());
        assertTrue(blankHsCodeResult.isEmpty());
        assertTrue(nullDestinationResult.isEmpty());

        verify(repo, never()).findActiveTariffsByHsCodeAndDestination(any(), any(), any());
    }

    @Test
    @DisplayName("should return list of active tariff when hsCode and destinationCountryId are valid")
    void shouldReturnActiveTariffWhenHsCodeAndDestinationValid() {
        String hsCode = "1234";
        Long destinationCountryId = dest.getId();

        when(repo.findActiveTariffsByHsCodeAndDestination(eq(hsCode), eq(destinationCountryId),
                any(LocalDateTime.class))).thenReturn(List.of(tariffA, tariffB));

        List<Tariff> result = service.findActiveTariffsByHsCodeAndDestination(hsCode, destinationCountryId);

        assertEquals(2, result.size());
        assertTrue(result.contains(tariffA));
        assertTrue(result.contains(tariffB));

        verify(repo).findActiveTariffsByHsCodeAndDestination(eq(hsCode), eq(destinationCountryId),
                any(LocalDateTime.class));
    }

    @Test
    @DisplayName("should return empty if hsCode is null or blank - findActiveTariffsByHsCode")
    void shouldReturnEmptyWhenHsCodeInvalid() {
        List<Tariff> nullHsCodeResult = service.findActiveTariffsByHsCode(null);
        List<Tariff> blankHsCodeResult = service.findActiveTariffsByHsCode("  ");

        assertTrue(nullHsCodeResult.isEmpty());
        assertTrue(blankHsCodeResult.isEmpty());

        verify(repo, never()).findActiveTariffsByHsCode(any(), any());
    }

    @Test
    @DisplayName("should return list of tariff when hsCode is valid")
    void shouldReturnListOfTariffWhenHsCodeValid() {
        String hsCode = "1234";

        when(repo.findActiveTariffsByHsCode(eq(hsCode), any(LocalDateTime.class)))
                .thenReturn(List.of(tariffA, tariffB));

        List<Tariff> result = service.findActiveTariffsByHsCode(hsCode);

        assertEquals(2, result.size());
        assertTrue(result.contains(tariffA));
        assertTrue(result.contains(tariffB));

        verify(repo).findActiveTariffsByHsCode(eq(hsCode), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("Should return empty list when candidate or destination is null")
    void shouldReturnEmptyWhenCandidateInvalid() {
        assertTrue(service.findActiveConflicts(null).isEmpty());
        Tariff candidate = new Tariff();
        candidate.setDestinationCountry(null);
        assertTrue(service.findActiveConflicts(tariffA).isEmpty());
    }

    @Test
    @DisplayName("Should call findByOriginIsoAndDestinationIso when origin is present")
    void shouldCallRepoFindByOriginAndDestination() {
        Tariff candidate = tariffA;
        candidate.setAppliesToAllHsCodes(true);
        Tariff existing = tariffB;
        existing.setEndDate(null);

        when(repo.findByOriginIsoAndDestinationIso("CA1", "CA2")).thenReturn(List.of(existing));

        List<Tariff> result = service.findActiveConflicts(candidate);

        assertEquals(1, result.size());
        assertSame(existing, result.get(0));
        verify(repo).findByOriginIsoAndDestinationIso("CA1", "CA2");
    }

    @Test
    @DisplayName("Should call findByDestinationCountryId when origin is null but destination.id exists")
    void shouldCallRepoFindByDestinationId() {
        Tariff candidate = new Tariff();
        candidate.setOriginCountry(null);
        candidate.setDestinationCountry(dest);
        candidate.setAppliesToAllHsCodes(true);

        tariffB.setEndDate(null);
        tariffB.setAppliesToAllHsCodes(true);

        when(repo.findByDestinationCountryId(dest.getId())).thenReturn(List.of(tariffB));

        List<Tariff> result = service.findActiveConflicts(candidate);

        assertEquals(1, result.size());
        assertSame(tariffB, result.get(0));
        verify(repo).findByDestinationCountryId(dest.getId());
    }

    @Test
    @DisplayName("Should update successfully when type unchanged")
    void shouldUpdateSuccessfullyWhenTypeUnchanged() {
        when(repo.findDetailedByTariffId(1)).thenReturn(java.util.Optional.of(tariffA));
        when(tradeTermTypeService.requireExisting("tariffA")).thenReturn("tariffA");
        when(repo.save(any())).thenReturn(tariffA);

        Tariff updated = new Tariff();
        updated.setRate(BigDecimal.TEN);
        updated.setDescription("Updated desc");
        updated.setStartDate(LocalDateTime.now());
        updated.setEndDate(LocalDateTime.now().plusDays(3));
        updated.setType("tariffA");
        updated.setOriginCountry(origin);
        updated.setDestinationCountry(dest);
        updated.setAppliesToAllHsCodes(true);

        Tariff result = service.update(1, updated);

        assertNotNull(result);
        assertEquals("Updated desc", result.getDescription());
        verify(repo).findDetailedByTariffId(1);
        verify(tradeTermTypeService, atLeastOnce()).requireExisting("tariffA");
        verify(repo).save(any());
    }

    @Test
    @DisplayName("Should return null when no existing tariff found in update")
    void shouldReturnNullWhenNoExistingTariff() {
        when(repo.findDetailedByTariffId(999)).thenReturn(java.util.Optional.empty());

        Tariff result = service.update(999, tariffA);

        assertNull(result);
        verify(repo).findDetailedByTariffId(999);
        verifyNoMoreInteractions(repo);
    }

    @Test
    @DisplayName("Should throw when destination country is missing during create()")
    void shouldThrowWhenDestinationMissing() {
        Tariff tariff = new Tariff();

        assertThrows(IllegalArgumentException.class, () -> service.create(tariff));
        verifyNoInteractions(repo, tradeTermTypeService);
    }

    @Test
    @DisplayName("Should throw when endDate is before or equal to startDate")
    void shouldThrowWhenEndDateInvalid() {
        Tariff tariff = new Tariff();
        tariff.setDestinationCountry(dest);
        tariff.setAppliesToAllHsCodes(true);
        tariff.setType("TT");
        tariff.setStartDate(LocalDateTime.now());
        tariff.setEndDate(LocalDateTime.now().minusDays(1));
        when(tradeTermTypeService.requireExisting("TT")).thenReturn("TT");

        assertThrows(IllegalStateException.class, () -> service.create(tariff));
        verify(tradeTermTypeService).requireExisting("TT");
        verify(repo, never()).save(any());
    }

    @Test
    @DisplayName("Should throw conflict exception when active tariff exists")
    void shouldThrowWhenConflictExists() {
        Tariff newTariff = new Tariff();
        newTariff.setDestinationCountry(dest);
        newTariff.setOriginCountry(origin);
        newTariff.setAppliesToAllHsCodes(true);
        newTariff.setType("T");
        newTariff.setStartDate(LocalDateTime.now());
        newTariff.setEndDate(LocalDateTime.now().plusDays(5));

        Tariff oldTariff = new Tariff();
        oldTariff.setDestinationCountry(dest);
        oldTariff.setOriginCountry(origin);
        oldTariff.setAppliesToAllHsCodes(true);
        oldTariff.setEndDate(null);

        when(tradeTermTypeService.requireExisting("T")).thenReturn("T");
        when(repo.findByOriginIsoAndDestinationIso("CA1", "CA2")).thenReturn(List.of(oldTariff));

        assertThrows(IllegalStateException.class, () -> service.create(newTariff));
        verify(repo, never()).save(any());
    }

    @Test
    @DisplayName("Should save successfully when no conflict and valid tariff")
    void shouldSaveSuccessfullyWhenValid() {
        Tariff newTariff = new Tariff();
        newTariff.setDestinationCountry(dest);
        newTariff.setOriginCountry(origin);
        newTariff.setAppliesToAllHsCodes(true);
        newTariff.setType("T");
        newTariff.setStartDate(LocalDateTime.now());
        newTariff.setEndDate(LocalDateTime.now().plusDays(10));

        when(tradeTermTypeService.requireExisting("T")).thenReturn("T");
        when(repo.findByOriginIsoAndDestinationIso("CA1", "CA2")).thenReturn(List.of());
        when(repo.save(any())).thenReturn(newTariff);

        Tariff result = service.create(newTariff);

        assertNotNull(result);
        verify(repo).save(any());
    }

    @Test
    @DisplayName("Should call correct repo method depending on order parameter")
    void shouldCallCorrectRepoMethodForSorting() {
        when(repo.findAllOrderByRateAsc()).thenReturn(List.of(tariffA));
        when(repo.findAllOrderByRateDesc()).thenReturn(List.of(tariffB));

        List<Tariff> ascResult = service.getAllSortedByRate("asc");
        List<Tariff> descResult = service.getAllSortedByRate("desc");

        assertEquals(List.of(tariffA), ascResult);
        assertEquals(List.of(tariffB), descResult);
        verify(repo).findAllOrderByRateAsc();
        verify(repo).findAllOrderByRateDesc();
    }

}
