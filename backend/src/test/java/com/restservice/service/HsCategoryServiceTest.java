package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restservice.model.HsCategory;
import com.restservice.repository.HsCategoryRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("HsCategoryService Unit Test")
class HsCategoryServiceTest {
    @Mock
    public HsCategoryRepository repo;

    @InjectMocks
    public HsCategoryService service;

    public HsCategory hsCategoryA;
    public HsCategory hsCategoryB;

    @BeforeEach
    void setUp() {
        hsCategoryA = new HsCategory();
        hsCategoryA.setHsCatCode("AA");
        hsCategoryA.setDescription("hsCategoryA's description");

        hsCategoryB = new HsCategory();
        hsCategoryB.setHsCatCode("BB");
        hsCategoryB.setDescription("hsCategoryB's description");
    }

    @Test
    @DisplayName("Should return all HsCategory when repository has records")
    void shouldReturnAllHsCategory() {
        when(repo.findAll()).thenReturn(List.of(hsCategoryA, hsCategoryB));

        List<HsCategory> resultHsCategory = service.getAll();

        assertEquals(2, resultHsCategory.size());
        assertEquals("AA", resultHsCategory.get(0).getHsCatCode());
        assertEquals("BB", resultHsCategory.get(1).getHsCatCode());
        verify(repo).findAll();
    }

    @Test
    @DisplayName("Should return all HsCategory when the repo has existing hscode")
    void shouldReturnCountryWhenHscodeExists() {
        when(repo.findById("AA")).thenReturn(java.util.Optional.of(hsCategoryA));

        HsCategory resultHsCategory = service.getById("AA");

        assertNotNull(resultHsCategory);
        assertEquals("AA", resultHsCategory.getHsCatCode());
        assertEquals("hsCategoryA's description", resultHsCategory.getDescription());
        verify(repo).findById("AA");
    }

    @Test
    @DisplayName("Should return null when HsCategory not found")
    void shouldReturnNullWhenHsCategoryNotFound() {
        when(repo.findById("ZZ")).thenReturn(java.util.Optional.empty());

        HsCategory resultHsCategory = service.getById("ZZ");

        assertNull(resultHsCategory);
        verify(repo).findById("ZZ");
    }

    @Test
    @DisplayName("Should save and return HS category")
    void shouldSaveAndReturnHsCategory() {
        when(repo.save(hsCategoryB)).thenReturn(hsCategoryB);

        HsCategory resultHsCategory = service.create(hsCategoryB);

        assertNotNull(resultHsCategory);
        assertEquals("hsCategoryB's description", resultHsCategory.getDescription());
        assertEquals("BB", resultHsCategory.getHsCatCode());
        verify(repo).save(resultHsCategory);
    }
}
