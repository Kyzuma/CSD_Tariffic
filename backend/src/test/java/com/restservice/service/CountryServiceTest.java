package com.restservice.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.restservice.model.Country;
import com.restservice.repository.CountryRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("CountryService Unit Test")
public class CountryServiceTest {
    @Mock
    private CountryRepository repo;

    @InjectMocks
    private CountryService service;
    private Country countryA;
    private Country countryB;

    @BeforeEach
    void setUp() {
        countryA = new Country();
        countryA.setId(1L);
        countryA.setName("countryA");
        countryA.setIsocode("CA1");

        countryB = new Country();
        countryB.setId(2L);
        countryB.setName("countryB");
        countryB.setIsocode("CA2");
    }

    @Test
    @DisplayName("Should return all countries when repository has records")
    void shouldReturnAllCountries() {
        when(repo.findAll()).thenReturn(List.of(countryA, countryB));

        List<Country> result = service.getAll();

        assertEquals(2, result.size());
        assertEquals("countryA", result.get(0).getName());
        assertEquals("countryB", result.get(1).getName());
        verify(repo).findAll();
    }

    @Test
    @DisplayName("Should return the countries when the repo has existing ID")
    void shouldReturnCountryWhenIdExists() {
        when(repo.findById(2L)).thenReturn(java.util.Optional.of(countryB));

        Country returnCountry = service.getById(2L);

        assertNotNull(returnCountry);
        assertEquals("countryB", returnCountry.getName());
        assertEquals("CA2", returnCountry.getIsocode());
    }

    @Test
    @DisplayName("Should return null when ID not found")
    void shouldReturnNullWhenIdNotFound() {
        when(repo.findById(10L)).thenReturn(java.util.Optional.empty());

        Country returnCountry = service.getById(10L);

        assertNull(returnCountry);
        verify(repo).findById(10L);
    }

    @Test
    @DisplayName("Should save and return new country")
    void shouldSaveAndReturnNewCountry() {
        when(repo.save(countryA)).thenReturn(countryA);

        Country returnCountry = service.create(countryA);

        assertNotNull(returnCountry);
        assertEquals("countryA", returnCountry.getName());
        verify(repo).save(countryA);
    }

    @Test
    @DisplayName("Should delete country by ID")
    void shouldDeleteCountryById() {
        doNothing().when(repo).deleteById(2L);

        service.delete(2L);

        verify(repo).deleteById(2L);
    }

    @Test
    @DisplayName("Should update existing country when ID exists")
    void shouldUpdateExistingCountry() {
        when(repo.findById(1L)).thenReturn(java.util.Optional.of(countryA));
        when(repo.save(any(Country.class))).thenAnswer(i -> i.getArgument(0));

        Country updated = new Country();
        updated.setName("UpdatedCountryA");
        updated.setIsocode("UCA1");

        Country finalCountry = service.update(1L, updated);

        assertNotNull(finalCountry);
        assertEquals("UpdatedCountryA", finalCountry.getName());
        assertEquals("UCA1", finalCountry.getIsocode());
        verify(repo).findById(1L);
        verify(repo).save(any(Country.class));
    }

    @Test
    @DisplayName("Should return null and not save when updating non-existing country")
    void shouldReturnNullWhenUpdatingNonExistingCountry() {
        when(repo.findById(10L)).thenReturn(java.util.Optional.empty());

        Country updated = new Country();
        updated.setName("NotSavedCountry");
        updated.setIsocode("NSCA1");

        Country finalCountry = service.update(10L, updated);

        assertNull(finalCountry);
        verify(repo).findById(10L);
        verify(repo, never()).save(any(Country.class));
    }

    @Test
    @DisplayName("Should return country when isocode exists")
    void shouldReturnCountryWhenIsocodeExists() {
        when(repo.findByIsocode("CA1")).thenReturn(java.util.Optional.of(countryA));

        Country returnCountry = service.getByIsocode("CA1");

        assertNotNull(returnCountry);
        assertEquals("countryA", returnCountry.getName());
        verify(repo).findByIsocode("CA1");
    }

    @Test
    @DisplayName("Should return null when isocode does not exist")
    void shouldReturnNullWhenIsocodeNotFound() {
        when(repo.findByIsocode("100L")).thenReturn(java.util.Optional.empty());

        Country result = service.getByIsocode("100L");

        assertNull(result);
        verify(repo).findByIsocode("100L");
    }
}
