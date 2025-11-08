package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restservice.model.Setting;
import com.restservice.repository.SettingRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("SettingService Unit Tests")
class SettingServiceTest {
    @Mock
    private SettingRepository repo;

    @InjectMocks
    private SettingService service;

    private Setting settingA;
    private Setting settingB;

    @BeforeEach
    void setUp() {
        settingA = new Setting();
        settingA.setId(1);
        settingA.setSettingKey("settingKey1");
        settingA.setSettingValue("settingValue1");

        settingB = new Setting();
        settingB.setId(2);
        settingB.setSettingKey("settingKey2");
        settingB.setSettingValue("settingValue2");
    }

    @Test
    @DisplayName("Should return setting when key exists")
    void shouldReturnSettingWhenKeyExists() {
        when(repo.findBySettingKey("settingKey1")).thenReturn(java.util.Optional.of(settingA));

        Setting result = service.getByKey("settingKey1");

        assertNotNull(result);
        assertEquals("settingValue1", result.getSettingValue());
        verify(repo).findBySettingKey("settingKey1");
    }

    @Test
    @DisplayName("Should return null when key does not exists")
    void shouldReturnNullWhenKeyNotFound() {
        when(repo.findBySettingKey("settingKey1")).thenReturn(java.util.Optional.empty());

        Setting resultSetting = service.getByKey("settingKey1");

        assertNull(resultSetting);
        verify(repo).findBySettingKey("settingKey1");
    }

    @Test
    @DisplayName("Should save and return setting")
    void shouldSaveAndReturnSetting() {
        when(repo.save(settingB)).thenReturn(settingB);

        Setting resultSetting = service.save(settingB);

        assertNotNull(resultSetting);
        assertEquals("settingKey2", resultSetting.getSettingKey());
        assertEquals("settingValue2", resultSetting.getSettingValue());
        verify(repo).save(settingB);
    }

    @Test
    @DisplayName("Should update existing setting value when key exists")
    void shouldUpdateExistingSettingValue() {
        when(repo.findBySettingKey("settingKey1")).thenReturn(java.util.Optional.of(settingA));
        when(repo.save(settingA)).thenReturn(settingA);

        Setting result = service.updateOrCreate("settingKey1", "newSettingValue1");

        assertNotNull(result);
        assertEquals("newSettingValue1", result.getSettingValue());
        verify(repo).findBySettingKey("settingKey1");
        verify(repo).save(settingA);
    }

    @Test
    @DisplayName("Should create new setting value when key does not exists")
    void shouldCreateNewSettingValue() {
        when(repo.findBySettingKey("settingKey2")).thenReturn(java.util.Optional.empty());
        when(repo.save(any(Setting.class))).thenReturn(settingB);

        Setting resultSetting = service.updateOrCreate("settingKey2","settingValue2");

        assertNotNull(resultSetting);
        assertEquals("settingValue2", resultSetting.getSettingValue());
        verify(repo).findBySettingKey("settingKey2");
        verify(repo).save(any(Setting.class));
    }

}
