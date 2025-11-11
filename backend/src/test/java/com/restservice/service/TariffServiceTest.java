package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restservice.dto.TariffCategoryTrend;
import com.restservice.dto.TariffInsightsResponse;
import com.restservice.model.Country;
import com.restservice.model.HsCode;
import com.restservice.model.Tariff;
import com.restservice.repository.TariffRepository;
import com.restservice.service.TariffService.CursorPage;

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

    @Test
    @DisplayName("Should clamp limit correctly and return page with hasMore=false")
    void shouldClampLimitAndReturnPageWithoutMore() {
        int limit = -5;
        when(repo.findPageAfter(isNull(), any())).thenReturn(List.of(tariffA));

        CursorPage<Tariff> result = service.getPublicPage(null, limit);

        assertNotNull(result);
        assertEquals(1, result.items().size());
        assertEquals(tariffA, result.items().get(0));
        assertFalse(result.hasMore());
        assertNull(result.nextCursor());
        verify(repo).findPageAfter(isNull(), any());
    }

    @Test
    @DisplayName("Should cap limit at 200 when value exceeds upper bound")
    void shouldCapLimitAt200() {
        int limit = 500; // capped to 200
        when(repo.findPageAfter(isNull(), any())).thenReturn(List.of(tariffA, tariffB));

        CursorPage<Tariff> result = service.getPublicPage(null, limit);

        assertNotNull(result);
        assertEquals(2, result.items().size());
        assertTrue(result.items().contains(tariffA));
        assertTrue(result.items().contains(tariffB));
        assertFalse(result.hasMore());
        verify(repo).findPageAfter(isNull(), any());
    }

    @Test
    @DisplayName("Should correctly set hasMore=true and compute nextCursor")
    void shouldReturnHasMoreTrueAndNextCursor() {
        Tariff extraTariff = new Tariff();
        extraTariff.setTariffId(3);
        when(repo.findPageAfter(isNull(), any())).thenReturn(List.of(tariffA, tariffB, extraTariff));

        CursorPage<Tariff> result = service.getPublicPage(null, 2);

        assertNotNull(result);
        assertTrue(result.hasMore());
        assertEquals(2, result.items().size());
        assertEquals(tariffB.getTariffId(), result.nextCursor());
        verify(repo).findPageAfter(isNull(), any());
    }

    @Test
    @DisplayName("Should return false when either tariff is null")
    void shouldReturnFalseWhenEitherTariffIsNull() {
        assertFalse(service.overlapsOnHsCodes(null, tariffA));
        assertFalse(service.overlapsOnHsCodes(tariffA, null));
    }

    @Test
    @DisplayName("Should return true when either tariff applies to all HS codes")
    void shouldReturnTrueWhenEitherAppliesToAllHsCodes() {
        tariffA.setAppliesToAllHsCodes(true);
        tariffB.setAppliesToAllHsCodes(false);
        assertTrue(service.overlapsOnHsCodes(tariffA, tariffB));

        tariffA.setAppliesToAllHsCodes(false);
        tariffB.setAppliesToAllHsCodes(true);
        assertTrue(service.overlapsOnHsCodes(tariffA, tariffB));
    }

    @Test
    @DisplayName("Should return false when both tariffs have disjoint HS codes")
    void shouldReturnFalseForDisjointHsCodes() {
        tariffA.setAppliesToAllHsCodes(false);
        tariffB.setAppliesToAllHsCodes(false);

        HsCode hs1 = new HsCode();
        hs1.setHsCode("1001");
        tariffA.setHsCodes(Set.of(hs1));

        HsCode hs2 = new HsCode();
        hs2.setHsCode("2002");
        tariffB.setHsCodes(Set.of(hs2));

        assertFalse(service.overlapsOnHsCodes(tariffA, tariffB));
    }

    @Test
    @DisplayName("Should return true when tariffs share at least one HS code")
    void shouldReturnTrueForSharedHsCodes() {
        HsCode hs1 = new HsCode();
        hs1.setHsCode("1001");

        tariffA.setHsCodes(Set.of(hs1));

        HsCode hs2 = new HsCode();
        hs2.setHsCode("1001");

        tariffB.setHsCodes(Set.of(hs2));

        assertTrue(service.overlapsOnHsCodes(tariffA, tariffB));
    }

    @Test
    @DisplayName("getInsights: should map recent and upcoming events correctly")
    void shouldMapRecentAndUpcomingEventsCorrectly() {
        when(repo.findCategoryTrends()).thenReturn(List.of());
        when(repo.findTop5ByOrderByStartDateDesc()).thenReturn(List.of(tariffA));
        when(repo.findTop5ByEndDateAfterOrderByEndDateAsc(any())).thenReturn(List.of(tariffB));

        TariffInsightsResponse result = service.getInsights();

        assertEquals(1, result.recentAdjustments().size());
        assertEquals(1, result.upcomingReviews().size());
    }

    @Test
    @DisplayName("getInsights: should truncate category trends to 4 when more exist")
    void shouldTruncateCategoryTrendsToTopFour() {
        List<TariffCategoryTrend> trends = List.of(new TariffCategoryTrend("A", null, 1L, 0),
                new TariffCategoryTrend("B", null, 2L, 0), new TariffCategoryTrend("C", null, 3L, 0),
                new TariffCategoryTrend("D", null, 4L, 0), new TariffCategoryTrend("E", null, 5L, 0));

        when(repo.countTariffs()).thenReturn(10L);
        when(repo.findCategoryTrends()).thenReturn(trends);
        when(repo.findTop5ByOrderByStartDateDesc()).thenReturn(List.of());
        when(repo.findTop5ByEndDateAfterOrderByEndDateAsc(any())).thenReturn(List.of());

        TariffInsightsResponse result = service.getInsights();

        assertEquals(4, result.categoryTrends().size());
        assertEquals("A", result.categoryTrends().get(0).categoryCode());
    }

    @Test
    @DisplayName("getInsights: should return correct counts and dates")
    void shouldReturnAllCountsAndDatesCorrectly() {
        LocalDateTime lastUpdated = LocalDateTime.now().minusDays(1);

        when(repo.countTariffs()).thenReturn(100L);
        when(repo.countActiveTariffs(any())).thenReturn(80L);
        when(repo.countOriginMarkets()).thenReturn(5L);
        when(repo.countDestinationMarkets()).thenReturn(6L);
        when(repo.findLatestStartDate()).thenReturn(lastUpdated);
        when(repo.findCategoryTrends()).thenReturn(List.of());
        when(repo.findTop5ByOrderByStartDateDesc()).thenReturn(List.of());
        when(repo.findTop5ByEndDateAfterOrderByEndDateAsc(any())).thenReturn(List.of());

        TariffInsightsResponse result = service.getInsights();

        assertEquals(100L, result.totalTariffs());
        assertEquals(80L, result.activeTariffs());
        assertEquals(5L, result.originMarkets());
        assertEquals(6L, result.destinationMarkets());
        assertEquals(lastUpdated, result.lastUpdated());
    }

    @Test
    @DisplayName("createWithHistory() should delegate to doCreateWithRules and return result")
    void shouldDelegateToDoCreateWithRulesWhenCallingCreateWithHistory() {
        boolean confirm = true;

        TariffService spyService = spy(service);
        Tariff expectedTariff = new Tariff();
        doReturn(expectedTariff).when(spyService).doCreateWithRules(tariffA, confirm);

        Tariff result = spyService.createWithHistory(tariffA, confirm);

        assertSame(expectedTariff, result);
        verify(spyService).doCreateWithRules(tariffA, confirm);
    }

    @Test
    @DisplayName("Should return list of active tariffs")
    void shouldReturnListOfActiveTariffs() {
        when(repo.findActiveTariffs(any(LocalDateTime.class))).thenReturn(List.of(tariffA, tariffB));

        List<Tariff> result = service.findActiveTariffs();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(tariffA));
        assertTrue(result.contains(tariffB));
        verify(repo).findActiveTariffs(any(LocalDateTime.class));
    }

    @Test
    @DisplayName("Should throw when trying to change existing trade term type")
    void shouldThrowWhenChangingTradeTermType() {
        tariffA.setType("TYPE_A");

        Tariff updated = new Tariff();
        updated.setType("TYPE_B");

        when(repo.findDetailedByTariffId(1)).thenReturn(java.util.Optional.of(tariffA));
        when(tradeTermTypeService.requireExisting("TYPE_B")).thenReturn("TYPE_B");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.update(1, updated));

        assertEquals("Trade term type cannot be changed once created.", ex.getMessage());
        verify(repo).findDetailedByTariffId(1);
    }

    @Test
    @DisplayName("Should throw when both existing and incoming trade term type are missing")
    void shouldThrowExceptionWhenTypeMissing() {
        tariffA.setType(null);

        Tariff updated = new Tariff();
        updated.setType(null);

        when(repo.findDetailedByTariffId(1)).thenReturn(java.util.Optional.of(tariffA));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.update(1, updated));

        assertEquals("Trade term type is required.", ex.getMessage());
        verify(repo).findDetailedByTariffId(1);
    }

    @Test
    @DisplayName("doCreateWithRules: throw when appliesToAllHsCodes=false and hsCodes is null or empty")
    void shouldThrowExceptionWhenAppliesToAllHsCodesFalseAndNoHsCodes() {
        tariffA.setAppliesToAllHsCodes(false);
        tariffA.setHsCodes(null);
        tariffA.setType("T");

        IllegalStateException exNull = assertThrows(IllegalStateException.class, () -> service.create(tariffA));

        assertEquals("At least one HS code is required when appliesToAllHsCodes is false.", exNull.getMessage());
        verify(repo, never()).save(any());

        tariffB.setAppliesToAllHsCodes(false);
        tariffB.setHsCodes(java.util.Collections.emptySet());
        tariffB.setType("T");

        IllegalStateException exEmpty = assertThrows(IllegalStateException.class, () -> service.create(tariffB));

        assertEquals("At least one HS code is required when appliesToAllHsCodes is false.", exEmpty.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void whenDestinationCountryHasId_shouldCallFindByDestinationCountryId_andThrowOnActiveConflict() {
        Tariff newTariff = new Tariff();
        newTariff.setDestinationCountry(dest);
        newTariff.setAppliesToAllHsCodes(true);
        newTariff.setType("T");
        newTariff.setStartDate(LocalDateTime.now());

        tariffA.setEndDate(null);

        when(repo.findByDestinationCountryId(2L)).thenReturn(List.of(tariffA));
        when(tradeTermTypeService.requireExisting("T")).thenReturn("T");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.createWithHistory(newTariff, false));

        assertEquals("Conflict detected: active tariff exists. Confirm to proceed with creation.", ex.getMessage());
        verify(repo).findByDestinationCountryId(2L);
        verify(repo, never()).save(any());
    }

}
