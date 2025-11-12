package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restservice.model.Country;
import com.restservice.model.DestinationCharge;
import com.restservice.model.HsCode;
import com.restservice.repository.DestinationChargeRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("DestinationChargeService Unit Testing")
class DestinationChargeServiceTest {
    @Mock
    private DestinationChargeRepository repo;

    @InjectMocks
    private DestinationChargeService service;

    private DestinationCharge charge1;
    private DestinationCharge charge2;
    private Country countryA;

    @BeforeEach
    void setUp() {
        countryA = new Country();
        countryA.setId(1L);
        countryA.setName("countryA");
        countryA.setIsocode("CA1");

        HsCode hs = new HsCode();
        hs.setHsCode("111111");

        charge1 = new DestinationCharge();
        charge1.setId(10L);
        charge1.setCountry(countryA);
        charge1.setTaxType("typeA");
        charge1.setRate(BigDecimal.valueOf(5));
        charge1.setAppliesToAllHsCodes(false);
        charge1.setHsCodes(new HashSet<>(Set.of(hs)));

        charge2 = new DestinationCharge();
        charge2.setId(20L);
        charge2.setCountry(countryA);
        charge2.setTaxType("typeB");
        charge2.setRate(BigDecimal.valueOf(10));
        charge2.setAppliesToAllHsCodes(true);
        charge2.setHsCodes(new HashSet<>(Set.of(hs)));
    }

    @Test
    @DisplayName("Should return all destination charges")
    void shouldReturnAllCharges() {
        when(repo.findAll()).thenReturn(List.of(charge1, charge2));

        List<DestinationCharge> result = service.getAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(charge1));
        assertTrue(result.contains(charge2));
        verify(repo).findAll();
    }

    @Test
    @DisplayName("Should return charge by ID when found")
    void shouldReturnChargeById() {
        when(repo.findById(10L)).thenReturn(java.util.Optional.of(charge1));

        DestinationCharge result = service.getById(10L);

        assertNotNull(result);
        assertEquals("typeA", result.getTaxType());
        verify(repo).findById(10L);
    }

    @Test
    @DisplayName("Should return null when ID not found")
    void shouldReturnNullWhenIdNotFound() {
        when(repo.findById(100L)).thenReturn(java.util.Optional.empty());

        DestinationCharge result = service.getById(100L);

        assertNull(result);
        verify(repo).findById(100L);
    }

    @Test
    @DisplayName("Should create and save new destination charge")
    void shouldCreateDestinationCharge() {
        when(repo.findByTaxTypeAndCountry("typeA", 1L)).thenReturn(List.of());
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        DestinationCharge resultDestinationCharge = service.create(charge1);

        assertNotNull(resultDestinationCharge);
        verify(repo).findByTaxTypeAndCountry("typeA", 1L);
        verify(repo).save(any());
    }

    @Test
    @DisplayName("Should clear HS codes when appliesToAllHsCodes is true")
    void shouldClearHsCodesWhenAllHsCodesTrue() {
        charge1.setAppliesToAllHsCodes(true);
        when(repo.findByTaxTypeAndCountry("typeA", 1L)).thenReturn(List.of());
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        DestinationCharge result = service.create(charge1);

        assertTrue(result.getHsCodes().isEmpty());
        verify(repo).save(any());
    }

    @Test
    @DisplayName("Should throw exception when no HS codes and appliesToAllHsCodes is false")
    void shouldThrowWhenHsCodesEmpty() {
        charge1.setHsCodes(new HashSet<>());

        when(repo.findByTaxTypeAndCountry("typeA", 1L)).thenReturn(List.of());

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.create(charge1));

        assertTrue(ex.getMessage().contains("At least one HS code"));
    }

    @Test
    @DisplayName("Should return null when updating non-existent charge")
    void shouldReturnNullWhenUpdatingMissing() {
        when(repo.findById(100L)).thenReturn(java.util.Optional.empty());

        DestinationCharge resultDestinationCharge = service.update(100L, charge1);

        assertNull(resultDestinationCharge);
    }

    @Test
    @DisplayName("Should delete charge by ID")
    void shouldDeleteChargeById() {
        doNothing().when(repo).deleteById(10L);

        service.delete(10L);

        verify(repo).deleteById(10L);
    }

    @Test
    @DisplayName("Should return empty list when destinationIso is blank")
    void shouldReturnEmptyListWhenIsoBlank() {
        List<DestinationCharge> result = service.findByHsCodeAndDestinationIso("111111", "   ");
        assertTrue(result.isEmpty());
        verify(repo, never()).findByHsCodeAndDestinationIso(any(), any());
    }

    @Test
    @DisplayName("Should return empty list when destinationIso is null")
    void shouldReturnEmptyListWhenIsoNull() {
        List<DestinationCharge> result = service.findByHsCodeAndDestinationIso("111111", null);
        assertTrue(result.isEmpty());
        verify(repo, never()).findByHsCodeAndDestinationIso(any(), any());
    }

    @Test
    @DisplayName("Should return charges when valid hsCode and iso provided")
    void shouldReturnChargesWhenParamsValid() {
        when(repo.findByHsCodeAndDestinationIso("111111", "CA1")).thenReturn(List.of(charge1, charge2));

        List<DestinationCharge> result = service.findByHsCodeAndDestinationIso("111111", "CA1");

        assertEquals(2, result.size());
        verify(repo).findByHsCodeAndDestinationIso("111111", "CA1");
    }

    @Test
    @DisplayName("Should throw exception when same taxType already exists for country")
    void shouldThrowWhenDuplicateTypeExists() {
        DestinationCharge existing = new DestinationCharge();
        existing.setTaxType("typeA");
        existing.setCountry(countryA);
        existing.setAppliesToAllHsCodes(false);

        when(repo.findByTaxTypeAndCountry("typeA", 1L)).thenReturn(List.of(existing));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.create(charge1));

        assertTrue(ex.getMessage()
                .contains("A destination charge with this type already exists for the selected country."));
    }

    @Test
    @DisplayName("Should throw exception when mixing appliesToAllHsCodes with specific entries")
    void shouldThrowWhenMixingHsCodeScopes() {
        DestinationCharge conflictDestinationCharge = new DestinationCharge();
        conflictDestinationCharge.setTaxType("typeA");
        conflictDestinationCharge.setCountry(countryA);
        conflictDestinationCharge.setAppliesToAllHsCodes(true);

        charge1.setAppliesToAllHsCodes(false);
        when(repo.findByTaxTypeAndCountry("typeA", 1L)).thenReturn(List.of(conflictDestinationCharge));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.create(charge1));

        assertTrue(ex.getMessage().contains("Cannot mix 'applies to all HS codes' with HS-specific entries."));
    }

    @Test
    @DisplayName("Should update existing destination charge correctly")
    void shouldUpdateExistingDestinationCharge() {
        HsCode newHs = new HsCode();
        newHs.setHsCode("222222");

        DestinationCharge updatedCharge = new DestinationCharge();
        updatedCharge.setCountry(countryA);
        updatedCharge.setTaxType("typeUpdated");
        updatedCharge.setRate(BigDecimal.valueOf(12));
        updatedCharge.setAppliesToAllHsCodes(false);
        updatedCharge.setHsCodes(new HashSet<>(Set.of(newHs)));

        when(repo.findById(10L)).thenReturn(java.util.Optional.of(charge1));
        when(repo.save(any(DestinationCharge.class))).thenAnswer(inv -> inv.getArgument(0));

        DestinationCharge result = service.update(10L, updatedCharge);

        assertNotNull(result);
        assertEquals("typeUpdated", result.getTaxType());
        assertEquals(BigDecimal.valueOf(12), result.getRate());
        assertEquals(countryA, result.getCountry());
        assertFalse(result.isAppliesToAllHsCodes());
        assertTrue(result.getHsCodes().stream().anyMatch(h -> h.getHsCode().equals("222222")));
        assertEquals(1, result.getHsCodes().size());
        verify(repo).findById(10L);
        verify(repo).save(any(DestinationCharge.class));
    }

    @Test
    @DisplayName("Should clear HS codes when updated to apply to all HS codes")
    void shouldClearHsCodesWhenUpdatedToAllHsCodes() {
        DestinationCharge updatedCharge = new DestinationCharge();
        updatedCharge.setCountry(countryA);
        updatedCharge.setTaxType("typeB");
        updatedCharge.setRate(BigDecimal.valueOf(8));
        updatedCharge.setAppliesToAllHsCodes(true);
        updatedCharge.setHsCodes(charge1.getHsCodes());

        when(repo.findById(10L)).thenReturn(java.util.Optional.of(charge1));
        when(repo.save(any(DestinationCharge.class))).thenAnswer(inv -> inv.getArgument(0));

        DestinationCharge result = service.update(10L, updatedCharge);

        assertNotNull(result);
        assertTrue(result.isAppliesToAllHsCodes());
        assertTrue(result.getHsCodes().isEmpty());
        verify(repo).findById(10L);
        verify(repo).save(any(DestinationCharge.class));
    }

    @Test
    @DisplayName("Should return null when updating charge that does not exist")
    void shouldReturnNullWhenUpdatingNonExistentCharge() {
        when(repo.findById(999L)).thenReturn(java.util.Optional.empty());

        DestinationCharge result = service.update(999L, charge1);

        assertNull(result);
        verify(repo).findById(999L);
        verify(repo, never()).save(any());
    }

    @Test
    @DisplayName("Should return early if charge = null in normaliseHsCodes")
    void shouldHandleNullChargeInUpdateGracefully() {
        DestinationCharge result = service.update(10L, null);
        assertNull(result);
    }

    @Test
    @DisplayName("Should return early if charge = null in validateUniqueness")
    void shouldHandleNullChargeInValidateUniqueness() {
        DestinationCharge result = service.update(10L, null);

        assertNull(result);
        verify(repo, never()).save(any());
    }

    @Test
    @DisplayName("Should return early if taxType = null validateUniqueness")
    void shouldHandleNullTaxTypeGracefully() {
        DestinationCharge updatedCharge = new DestinationCharge();
        updatedCharge.setCountry(countryA);
        updatedCharge.setTaxType(null);
        updatedCharge.setRate(BigDecimal.TEN);
        updatedCharge.setAppliesToAllHsCodes(true);
        updatedCharge.setHsCodes(new HashSet<>());

        when(repo.findById(10L)).thenReturn(java.util.Optional.of(charge1));
        when(repo.save(any(DestinationCharge.class))).thenAnswer(inv -> inv.getArgument(0));

        DestinationCharge result = service.update(10L, updatedCharge);

        assertNotNull(result);
        verify(repo).findById(10L);
        verify(repo).save(any());
    }

    @Test
    @DisplayName("Should handle blank taxType gracefully in validateUniqueness")
    void shouldHandleBlankTaxTypeGracefully() {
        DestinationCharge updatedCharge = new DestinationCharge();
        updatedCharge.setCountry(countryA);
        updatedCharge.setTaxType("   "); // triggers taxType.isBlank()
        updatedCharge.setRate(BigDecimal.ONE);
        updatedCharge.setAppliesToAllHsCodes(true);
        updatedCharge.setHsCodes(new HashSet<>());

        when(repo.findById(10L)).thenReturn(java.util.Optional.of(charge1));
        when(repo.save(any(DestinationCharge.class))).thenAnswer(inv -> inv.getArgument(0));

        DestinationCharge result = service.update(10L, updatedCharge);

        assertNotNull(result);
        verify(repo).findById(10L);
        verify(repo).save(any());
    }

    @Test
    @DisplayName("Should throw when updating to appliesToAllHsCodes but conflict has specific HS codes (final branch)")
    void shouldThrowWhenUpdatingToAllHsCodesWhileConflictHasSpecificHsCodes() {
        when(repo.findById(10L)).thenReturn(java.util.Optional.of(charge1));

        DestinationCharge updatedCharge = new DestinationCharge();
        updatedCharge.setCountry(countryA);
        updatedCharge.setTaxType("typeA");
        updatedCharge.setRate(BigDecimal.valueOf(15));
        updatedCharge.setAppliesToAllHsCodes(true);
        updatedCharge.setHsCodes(new HashSet<>());

        DestinationCharge conflicting = new DestinationCharge();
        conflicting.setId(99L);
        conflicting.setCountry(countryA);
        conflicting.setTaxType("typeA");
        conflicting.setAppliesToAllHsCodes(false);

        when(repo.findByTaxTypeAndCountry("typeA", 1L)).thenReturn(List.of(conflicting));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.update(10L, updatedCharge));

        assertTrue(ex.getMessage().contains("Cannot mix 'applies to all HS codes' with HS-specific entries."));
        verify(repo).findById(10L);
        verify(repo).findByTaxTypeAndCountry("typeA", 1L);
    }

    @Test
    @DisplayName("normaliseHsCodes: initializes empty set when hsCodes is null and appliesToAllHsCodes is true (no throw)")
    void shouldInitializeEmptyHsCodesWhenNullAndAppliesToAllTrue() {
        // Arrange
        charge1.setHsCodes(null);
        charge1.setAppliesToAllHsCodes(true);

        assertDoesNotThrow(() -> service.normaliseHsCodes(charge1));
        assertNotNull(charge1.getHsCodes());
        assertTrue(charge1.getHsCodes().isEmpty());
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("normaliseHsCodes: should return early when charge is null")
    void shouldReturnEarlyWhenChargeIsNull() {
        assertDoesNotThrow(() -> service.normaliseHsCodes(null));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("normaliseHsCodes: clears hsCodes when appliesToAllHsCodes is true")
    void shouldClearHsCodesWhenAppliesToAllTrue() {
        charge2.setAppliesToAllHsCodes(true);
        assertFalse(charge2.getHsCodes().isEmpty());

        service.normaliseHsCodes(charge2);

        assertTrue(charge2.getHsCodes().isEmpty());
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("normaliseHsCodes: throws when hsCodes empty and appliesToAllHsCodes false")
    void shouldThrowWhenHsCodesEmptyAndNotAppliesToAll() {
        charge1.setHsCodes(new HashSet<>());
        charge1.setAppliesToAllHsCodes(false);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.normaliseHsCodes(charge1));

        assertTrue(ex.getMessage().contains("At least one HS code is required"));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("initialiseRelations: should handle null charge gracefully")
    void shouldHandleNullChargeInInitialiseRelations() throws Exception {
        var method = DestinationChargeService.class.getDeclaredMethod("initialiseRelations", DestinationCharge.class);
        method.setAccessible(true);
        assertDoesNotThrow(() -> method.invoke(service, (Object) null));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("initialiseRelations: should traverse nested fields without errors")
    void shouldTraverseNestedFieldsSafely() throws Exception {
        var method = DestinationChargeService.class.getDeclaredMethod("initialiseRelations", DestinationCharge.class);
        method.setAccessible(true);
        assertDoesNotThrow(() -> method.invoke(service, charge1));
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("buildConflictMessage: should handle null taxType gracefully")
    void shouldHandleNullTaxTypeInBuildConflictMessage() throws Exception {
        DestinationCharge charge = new DestinationCharge();
        charge.setTaxType(null);
        charge.setCountry(countryA);

        var method = DestinationChargeService.class.getDeclaredMethod("buildConflictMessage", DestinationCharge.class,
                String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, charge, "Missing tax type");

        assertTrue(result.contains("for countryA (CA1): Missing tax type"));
        assertFalse(result.contains("null"));
    }

    @Test
    @DisplayName("buildConflictMessage: should handle null country gracefully")
    void shouldHandleNullCountryInBuildConflictMessage() throws Exception {
        DestinationCharge charge = new DestinationCharge();
        charge.setTaxType("typeA");
        charge.setCountry(null);

        var method = DestinationChargeService.class.getDeclaredMethod("buildConflictMessage", DestinationCharge.class,
                String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, charge, "No country provided");

        assertTrue(result.contains("typeA for all countries: No country provided"));
    }

}
