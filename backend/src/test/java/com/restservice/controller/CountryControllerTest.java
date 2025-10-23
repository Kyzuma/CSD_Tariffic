package com.restservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restservice.model.Country;
import com.restservice.service.CountryService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;
import com.restservice.config.SecurityTestConfig;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Import(SecurityTestConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser
public class CountryControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private CountryService countryService;

    @MockBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createCountry_returnsCreated() throws Exception {
        Country c = new Country();
        c.setId(1L);
        c.setName("Testland");
        c.setIsocode("TL");

        Mockito.when(countryService.create(any(Country.class))).thenReturn(c);

        mvc.perform(
                post("/country").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(c)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Testland"));
    }

    @Test
    void getAllCountries_returnsList() throws Exception {
        Country a = new Country();
        a.setId(1L);
        a.setName("A");
        a.setIsocode("A");
        Country b = new Country();
        b.setId(2L);
        b.setName("B");
        b.setIsocode("B");

        Mockito.when(countryService.getAll()).thenReturn(List.of(a, b));

        mvc.perform(get("/country/public")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getCountryById_notFound() throws Exception {
        Mockito.when(countryService.getById(eq(99L))).thenReturn(null);

        mvc.perform(get("/country/99")).andExpect(status().isNotFound());
    }
}
