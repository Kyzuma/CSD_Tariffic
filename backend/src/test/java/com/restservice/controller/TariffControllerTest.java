package com.restservice.controller;

import com.restservice.model.Tariff;
import com.restservice.service.TariffService;
import com.restservice.repository.CountryRepository;
import com.restservice.repository.HsCodeRepository;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Import(SecurityTestConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser
public class TariffControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private TariffService tariffService;

    @MockBean
    private JwtDecoder jwtDecoder;

    @MockBean
    private HsCodeRepository hsCodeRepository;

    @MockBean
    private CountryRepository countryRepository;

    @Test
    void getAllTariffs_returnsList() throws Exception {
        Tariff t = new Tariff();
        t.setDescription("d");

        Mockito.when(tariffService.getAll()).thenReturn(List.of(t));

        mvc.perform(get("/tariffs/public")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getTariffById_notFound() throws Exception {
        Mockito.when(tariffService.getById(anyInt())).thenReturn(null);

        mvc.perform(get("/tariffs/public/999")).andExpect(status().isNotFound());
    }
}
