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

import com.restservice.model.DestinationChargeType;
import com.restservice.repository.DestinationChargeRepository;
import com.restservice.repository.DestinationChargeTypeRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("DestinationChargeTypeService Unit Test")
public class DestinationChargeTypeServiceTest {

    @Mock
    private DestinationChargeTypeRepository typeRepo;

    @Mock
    private DestinationChargeRepository chargeRepo;

    @InjectMocks
    private DestinationChargeTypeService service;

    private DestinationChargeType destChargeType1;
    private DestinationChargeType destChargeType2;
    private DestinationChargeType destChargeType3;

    @BeforeEach
    void setUp() {
        destChargeType1 = new DestinationChargeType("chargeType1");
        destChargeType2 = new DestinationChargeType("chargeType2");
        destChargeType3 = new DestinationChargeType("chargeType3");
    }

    @Test
    @DisplayName("Should return list of all charge type strings - sorted")
    void shouldReturnTypeList() {
        when(typeRepo.findAll()).thenReturn(List.of(destChargeType3, destChargeType2, destChargeType1));

        List<String> result = service.findAll();

        assertEquals(List.of("chargeType1", "chargeType2", "chargeType3"), result);
        verify(typeRepo).findAll();
    }

    @Test
    @DisplayName("Should create new DestinationChargeType when it does not exist")
    void shouldCreateNewType() {
        when(typeRepo.existsById("chargeType3")).thenReturn(false);
        when(typeRepo.save(any(DestinationChargeType.class))).thenReturn(destChargeType3);

        DestinationChargeType returnChargeType = service.create("chargeType3");

        assertEquals("chargeType3", returnChargeType.getType());
        verify(typeRepo).existsById("chargeType3");
        verify(typeRepo).save(any(DestinationChargeType.class));
    }

    @Test
    @DisplayName("Should throw exception when creating an existing type")
    void shouldThrowEceptionWhenCreateDupType() {
        when(typeRepo.existsById("chargeType1")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.create("chargeType1"));
        assertTrue(exception.getMessage().contains("already exists"));
        verify(typeRepo, never()).save(any());
    }

    @Test
    @DisplayName("Should normalize type name before creating")
    void shouldNormalizeAndCreateType() {
        when(typeRepo.existsById("chargeType1")).thenReturn(false);
        when(typeRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        DestinationChargeType returnChargeType = service.create("   chargeType1       ");

        assertEquals("chargeType1", returnChargeType.getType());
        verify(typeRepo).existsById("chargeType1");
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
        service.rename("chargeType1", "chargeType1");

        verifyNoInteractions(typeRepo);
        verifyNoInteractions(chargeRepo);
    }

    @Test
    @DisplayName("Should throw Exception when current type does not exist")
    void shouldThrowExceptionWhenTypeDoesNotExist() {
        when(typeRepo.existsById("chargeType1")).thenReturn(false);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.rename("chargeType1", "chargeType2"));

        assertEquals("Destination charge type not found: chargeType1", ex.getMessage());
        verify(typeRepo).existsById("chargeType1");
        verify(typeRepo, never()).existsById("chargeType2");
    }

    @Test
    @DisplayName("Should throw Exception when new type already exist")
    void shouldThrowExceptionWhenTypeAlreadyExist() {
        when(typeRepo.existsById("chargeType1")).thenReturn(true);
        when(typeRepo.existsById("chargeType2")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.rename("chargeType1", "chargeType2"));

        assertEquals("Destination charge type already exists: chargeType2", ex.getMessage());
        verify(typeRepo).existsById("chargeType1");
        verify(typeRepo).existsById("chargeType2");
        verifyNoMoreInteractions(typeRepo);
    }

    @Test
    @DisplayName("Should rename type when current exists and target does not")
    void shouldRenameSuccessfully() {
        when(typeRepo.existsById("chargeType1")).thenReturn(true);
        when(typeRepo.existsById("chargeType2")).thenReturn(false);

        service.rename("chargeType1", "chargeType2");

        verify(typeRepo).save(argThat(t -> t.getType().equals("chargeType2")));
        verify(typeRepo).flush();
        verify(chargeRepo).updateType("chargeType1", "chargeType2");
        verify(typeRepo).deleteById("chargeType1");
    }
}
