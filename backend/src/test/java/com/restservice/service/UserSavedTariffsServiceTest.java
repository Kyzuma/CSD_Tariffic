package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restservice.model.UserSavedTariffs;
import com.restservice.repository.UserSavedTariffsRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("User Saved Tariffs Service Unit Tests")
class UserSavedTariffsServiceTest {

    @Mock
    private UserSavedTariffsRepository repo;

    @InjectMocks
    private UserSavedTariffsService service;

    private UserSavedTariffs userSavedTariffs1;
    private UserSavedTariffs userSavedTariffs2;

    @BeforeEach
    void setUp() {
        userSavedTariffs1 = new UserSavedTariffs();
        userSavedTariffs1.setId(1);
        userSavedTariffs1.setTariffName("Test1");
        userSavedTariffs1.setProductPrice(BigDecimal.valueOf(20));
        userSavedTariffs1.setImportPrice(BigDecimal.valueOf(5));
        userSavedTariffs1.setOriginCountryName("Singapore");
        userSavedTariffs1.setOriginCountryIso("SG");
        userSavedTariffs1.setDestinationCountryName("United States");
        userSavedTariffs1.setDestinationCountryIso("US");
        userSavedTariffs1.setHsCodeLabel("010101");
        userSavedTariffs1.setTariffRate(BigDecimal.valueOf(2));
        userSavedTariffs1.setUuid("user-uuid-1");

        userSavedTariffs2 = new UserSavedTariffs();
        userSavedTariffs2.setId(2);
        userSavedTariffs2.setTariffName("Test2");
        userSavedTariffs2.setProductPrice(BigDecimal.valueOf(50));
        userSavedTariffs2.setImportPrice(BigDecimal.valueOf(10));
        userSavedTariffs2.setOriginCountryName("Canada");
        userSavedTariffs2.setOriginCountryIso("CA");
        userSavedTariffs2.setDestinationCountryName("Mexico");
        userSavedTariffs2.setDestinationCountryIso("MX");
        userSavedTariffs2.setHsCodeLabel("020202");
        userSavedTariffs2.setTariffRate(BigDecimal.valueOf(5));
        userSavedTariffs2.setUuid("user-uuid-2");
    }

    @Test
    @DisplayName("Should return all user saved tariffs when they exist")
    void testGetAllUserSavedTariffs() {
        // Arrange
        when(repo.findByUuid("user-uuid-1")).thenReturn(List.of(userSavedTariffs1));

        // Act
        List<UserSavedTariffs> result = service.getByUUID("user-uuid-1");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test1", result.get(0).getTariffName());
        verify(repo, times(1)).findByUuid("user-uuid-1");
    }

    @Test
    @DisplayName("Should delete user saved tariff by ID")
    void shouldDeleteUserSavedTariffById() {
        doNothing().when(repo).deleteById(1);

        service.delete(1);

        verify(repo).deleteById(1);
    }

    @Test
    @DisplayName("Should return UserSavedTariffs when ID exists")
    void shouldReturnUserSavedTariffsWhenIdExists() {
        when(repo.findById(1)).thenReturn(java.util.Optional.of(userSavedTariffs1));

        UserSavedTariffs result = service.getById(1);

        assertNotNull(result);
        assertEquals("Test1", result.getTariffName());
        verify(repo).findById(1);
    }

    @Test
    @DisplayName("Should return null when ID not found")
    void shouldReturnNullWhenIdNotFound() {
        when(repo.findById(100)).thenReturn(java.util.Optional.empty());

        UserSavedTariffs result = service.getById(100);

        assertNull(result);
        verify(repo).findById(100);
    }

    @Test
    @DisplayName("Should create new UserSavedTariffs when it does not exist")
    void shouldCreateNewTerm() {
        when(repo.save(userSavedTariffs2)).thenReturn(userSavedTariffs2);

        UserSavedTariffs returnUserSavedTariffs = service.create(userSavedTariffs2);

        assertNotNull(returnUserSavedTariffs);
        assertEquals(2, returnUserSavedTariffs.getId());
        assertEquals("Test2", returnUserSavedTariffs.getTariffName());
        verify(repo).save(userSavedTariffs2);
    }

    @Test
    @DisplayName("Should throw when payload is null")
    void shouldThrowWhenPayloadNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.create(null));
        assertEquals("Payload is required.", ex.getMessage());
    }

    @Test
    @DisplayName("Should default hsCodeLabel to 'All HS codes' when blank")
    void shouldDefaultHsCodeLabelWhenBlank() {
        UserSavedTariffs newTariff = new UserSavedTariffs();
        newTariff.setId(3);
        newTariff.setTariffName("NoLabel");
        newTariff.setHsCodeLabel("  "); // blank
        when(repo.save(any(UserSavedTariffs.class))).thenAnswer(inv -> inv.getArgument(0));

        UserSavedTariffs result = service.create(newTariff);

        assertEquals("All HS codes", result.getHsCodeLabel());
        verify(repo).save(any(UserSavedTariffs.class));
    }

}
