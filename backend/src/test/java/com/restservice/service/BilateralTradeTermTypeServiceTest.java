package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restservice.model.BilateralTradeTermType;
import com.restservice.repository.BilateralTradeTermTypeRepository;
import com.restservice.repository.TariffRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("BilateralTradeTermTypeService Unit Test")
class BilateralTradeTermTypeServiceTest {
    @Mock
    private BilateralTradeTermTypeRepository bilateralTradeTermRepo;

    @Mock
    private TariffRepository tariffRepo;

    @InjectMocks
    private BilateralTradeTermTypeService service;
    private BilateralTradeTermType bilatTradeTermA;
    private BilateralTradeTermType bilatTradeTermB;

    @BeforeEach
    void setUp() {
        bilatTradeTermA = new BilateralTradeTermType();
        bilatTradeTermA.setType("typeA");

        bilatTradeTermB = new BilateralTradeTermType();
        bilatTradeTermB.setType("typeB");
    }

    @Test
    @DisplayName("Should return list of all BilateralTradeTerm type strings - sorted")
    void shouldReturnTypeList() {
        when(bilateralTradeTermRepo.findAll()).thenReturn(List.of(bilatTradeTermA, bilatTradeTermB));

        List<String> result = service.findAll();

        assertEquals(List.of("typeA", "typeB"), result);
        verify(bilateralTradeTermRepo).findAll();
    }

    @Test
    @DisplayName("Should create new BilateralTradeTerm when it does not exist")
    void shouldCreateNewTerm() {
        when(bilateralTradeTermRepo.existsById("typeA")).thenReturn(false);
        when(bilateralTradeTermRepo.save(any(BilateralTradeTermType.class))).thenReturn(bilatTradeTermA);

        BilateralTradeTermType returnBilateralTradeTermType = service.create("typeA");

        assertNotNull(returnBilateralTradeTermType);
        assertEquals("typeA", returnBilateralTradeTermType.getType());
        verify(bilateralTradeTermRepo).existsById("typeA");
        verify(bilateralTradeTermRepo).save(any(BilateralTradeTermType.class));
    }

    @Test
    @DisplayName("Should throw exception when creating an existing term")
    void shouldThrowEceptionWhenCreateDupTerm() {
        when(bilateralTradeTermRepo.existsById("typeB")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.create("typeB"));

        assertTrue(exception.getMessage().contains("Trade term type already exists: "));
        verify(bilateralTradeTermRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should normalize type term before creating")
    void shouldNormalizeAndCreateTermType() {
        when(bilateralTradeTermRepo.existsById("typeB")).thenReturn(false);
        when(bilateralTradeTermRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        BilateralTradeTermType returnBilateralTradeTermType = service.create("   typeB          ");

        assertEquals("typeB", returnBilateralTradeTermType.getType());
        verify(bilateralTradeTermRepo).existsById("typeB");
    }

    @Test
    @DisplayName("Should throw exception when type is null")
    void shouldThrowExceptionWhenTypeIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.create(null));
        assertEquals("Type cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when type is empty")
    void shouldThrowExceptionWhenTypeIsEmpty() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.create(""));
        assertEquals("Type cannot be blank", ex.getMessage());
    }

    @Test
    @DisplayName("Should do nothing when current and new names are the same")
    void shouldDoNothingIfNamesAreSame() {
        service.rename("typeA", "typeA");

        verifyNoInteractions(bilateralTradeTermRepo);
        verifyNoInteractions(tariffRepo);
    }

    @Test
    @DisplayName("Should throw Exception when current type does not exist")
    void shouldThrowExceptionWhenTypeDoesNotExist() {
        when(bilateralTradeTermRepo.existsById("typeA")).thenReturn(false);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.rename("typeA", "typeB"));

        assertEquals("Trade term type not found: typeA", ex.getMessage());
        verify(bilateralTradeTermRepo).existsById("typeA");
        verify(bilateralTradeTermRepo, never()).existsById("typeB");
    }

    @Test
    @DisplayName("Should throw Exception when new type already exist")
    void shouldThrowExceptionWhenTypeAlreadyExist() {
        when(bilateralTradeTermRepo.existsById("typeA")).thenReturn(true);
        when(bilateralTradeTermRepo.existsById("typeB")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.rename("typeA", "typeB"));

        assertEquals("Trade term type already exists: typeB", ex.getMessage());
        verify(bilateralTradeTermRepo).existsById("typeA");
        verify(bilateralTradeTermRepo).existsById("typeB");
        verifyNoMoreInteractions(bilateralTradeTermRepo);
    }

    @Test
    @DisplayName("Should rename type when current exists and target does not")
    void shouldRenameSuccessfully() {
        when(bilateralTradeTermRepo.existsById("typeA")).thenReturn(true);
        when(bilateralTradeTermRepo.existsById("typeB")).thenReturn(false);

        service.rename("typeA", "typeB");

        verify(bilateralTradeTermRepo).save(argThat(t -> t.getType().equals("typeB")));
        verify(bilateralTradeTermRepo).flush();
        verify(tariffRepo).updateType("typeA", "typeB");
        verify(bilateralTradeTermRepo).deleteById("typeA");
    }

    @Test
    @DisplayName("Should throw when trade term type does not exist")
    void shouldThrowWhenTypeNotFound() {
        when(bilateralTradeTermRepo.existsById("typeA")).thenReturn(false);

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> service.requireExisting("typeA"));

        assertTrue(ex.getMessage().contains("Unknown trade term type: "));
        verify(bilateralTradeTermRepo).existsById("typeA");
    }
}
