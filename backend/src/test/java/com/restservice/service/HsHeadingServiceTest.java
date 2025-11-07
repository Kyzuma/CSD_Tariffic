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

import com.restservice.model.HsHeading;
import com.restservice.repository.HsHeadingRepository;

@ExtendWith(MockitoExtension.class)
class HsHeadingServiceTest {

    @Mock
    public HsHeadingRepository repo;

    @InjectMocks
    public HsHeadingService service;

    public HsHeading headingA;
    public HsHeading headingB;
    public HsHeading headingC;

    @BeforeEach
    void setUp() {
        headingA = new HsHeading();
        headingA.setHsCatCode("11");
        headingA.setHsHeadCode("33");
        headingA.setDescription("headingA's Description");

        headingB = new HsHeading();
        headingB.setHsCatCode("22");
        headingB.setHsHeadCode("44");
        headingB.setDescription("headingB's Description");

        headingC = new HsHeading();
        headingC.setHsCatCode("11");
        headingC.setHsHeadCode("55");
        headingC.setDescription("headingC's Description");
    }

    @Test
    @DisplayName("Should return all HS Heading")
    void shouldReturnAllHsHeading() {
        when(repo.findAll()).thenReturn(List.of(headingA, headingB));

        List<HsHeading> result = service.getAll();

        assertEquals(2, result.size());
        verify(repo).findAll();
    }

    @Test
    @DisplayName("Should save and return hs heading")
    void shouldSaveAndReturnHsCode() {
        when(repo.save(headingB)).thenReturn(headingB);

        HsHeading returnedHsHeading = service.create(headingB);

        assertNotNull(returnedHsHeading);
        assertEquals("22", returnedHsHeading.getHsCatCode());
        assertEquals("44", returnedHsHeading.getHsHeadCode());
        assertEquals("headingB's Description", returnedHsHeading.getDescription());
        verify(repo).save(returnedHsHeading);
    }

    @Test
    @DisplayName("Should find headings by HS category code")
    void shouldFindByHsCatCode() {
        when(repo.findByHsCatCode("11")).thenReturn(List.of(headingA, headingC));

        List<HsHeading> result = service.getByHsCatCode("11");

        assertEquals(2, result.size());
        verify(repo).findByHsCatCode("11");
    }

    @Test
    @DisplayName("Should return heading when HsHeading exists")
    void shouldReturnHeadingWhenIdExists() {
        when(repo.findByHsCatCodeAndHsHeadCode("11", "33")).thenReturn(java.util.Optional.of(headingA));

        HsHeading returnedHsHeading = service.getById("11", "33");

        assertNotNull(returnedHsHeading);
        assertEquals("headingA's Description", returnedHsHeading.getDescription());
        assertEquals("11", returnedHsHeading.getHsCatCode());
        assertEquals("33", returnedHsHeading.getHsHeadCode());
        verify(repo).findByHsCatCodeAndHsHeadCode("11", "33");
    }

    @Test
    @DisplayName("Should return null when the HsHeading does not exist in the repo")
    void shouldReturnNullWhenIdNotFound() {
        when(repo.findByHsCatCodeAndHsHeadCode("99", "99")).thenReturn(java.util.Optional.empty());

        HsHeading returnedHsHeading = service.getById("99", "99");

        assertNull(returnedHsHeading);
        verify(repo).findByHsCatCodeAndHsHeadCode("99", "99");
    }
}
