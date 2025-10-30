package com.restservice.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restservice.model.DestinationCharges;
import com.restservice.repository.DestinationChargesRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("DestinationChargesService Unit Tests")
public class DestinationChargesServiceTest {
    @Mock
    private DestinationChargesRepository repository;

    @InjectMocks
    private DestinationChargesService service;

    private DestinationCharges sampleCharge1;
    private DestinationCharges sampleCharge2;

    @BeforeEach
    void setup() {
        sampleCharge1 = new DestinationCharges();
        sampleCharge1.setId(1L);
        sampleCharge1.setRate(BigDecimal.valueOf(10.5));
        sampleCharge1.setTaxType("VAT");
        sampleCharge1.setCountryId(1L);
        sampleCharge1.setProductId(1L);
        sampleCharge1.setAppliesToAllHsCodes(true);

        sampleCharge2 = new DestinationCharges();
        sampleCharge2.setId(2L);
        sampleCharge2.setRate(BigDecimal.valueOf(20.0));
        sampleCharge2.setTaxType("GST");
        sampleCharge2.setCountryId(2L);
        sampleCharge2.setProductId(3L);
        sampleCharge2.setAppliesToAllHsCodes(false);
    }

    @Test
    @DisplayName("Should return all charges when data exists")
    void getAll_ShouldReturnList_WhenDataExists() {
        when(repository.findAll()).thenReturn(Arrays.asList(sampleCharge1, sampleCharge2));

        List<DestinationCharges> result = service.getAll();

        assertEquals(2, result.size());
        assertEquals("VAT", result.get(0).getTaxType());
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no data exists")
    void getAll_ShouldReturnEmptyList_WhenNoData() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<DestinationCharges> result = service.getAll();

        assertTrue(result.isEmpty());
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return charge when found by ID")
    void getById_ShouldReturnCharge_WhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleCharge1));

        DestinationCharges result = service.getById(1L);

        assertEquals(sampleCharge1, result);
        verify(repository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when ID not found")
    void getById_ShouldThrowException_WhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getById(999L));
        assertTrue(ex.getMessage().contains("999"));
        verify(repository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should save new charge successfully")
    void create_ShouldSaveCharge() {
        when(repository.save(any(DestinationCharges.class))).thenReturn(sampleCharge1);

        DestinationCharges saved = service.create(sampleCharge1);

        assertNotNull(saved);
        verify(repository, times(1)).save(sampleCharge1);
    }

    @Test
    @DisplayName("Should update existing charge successfully")
    void update_ShouldModifyCharge_WhenExists() {
        DestinationCharges updated = new DestinationCharges(1L, BigDecimal.valueOf(15.0), "VAT", 1L, 1L, false);
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.save(any(DestinationCharges.class))).thenReturn(updated);

        DestinationCharges result = service.update(1L, updated);

        assertEquals(BigDecimal.valueOf(15.0), result.getRate());
        verify(repository, times(1)).save(updated);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent charge")
    void update_ShouldThrow_WhenNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.update(99L, sampleCharge1));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Should delete charge when found")
    void delete_ShouldRemoveCharge() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent charge")
    void delete_ShouldThrow_WhenNotFound() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.delete(1L));
        verify(repository, never()).deleteById(any());
    }
}
