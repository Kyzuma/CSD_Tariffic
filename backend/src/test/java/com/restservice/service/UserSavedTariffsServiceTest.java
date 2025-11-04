package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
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
public class UserSavedTariffsServiceTest {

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

}
