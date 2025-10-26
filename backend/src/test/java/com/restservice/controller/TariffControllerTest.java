package com.restservice.controller;

import com.restservice.config.SecurityTestConfig;
import com.restservice.model.Tariff;
import com.restservice.repository.CountryRepository;
import com.restservice.repository.HsCodeRepository;
import com.restservice.service.TariffService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.nullable;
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

        TariffService.CursorPage<Tariff> page = new TariffService.CursorPage<>(List.of(t), null, false);
        Mockito.when(tariffService.getPublicPage(nullable(Integer.class), any(Integer.class))).thenReturn(page);

        mvc.perform(get("/tariffs/public")).andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].description").value("d")).andExpect(jsonPath("$.hasMore").value(false));
    }

    @Test
    void getTariffById_notFound() throws Exception {
        Mockito.when(tariffService.getById(Mockito.anyInt())).thenReturn(null);

        mvc.perform(get("/tariffs/public/999")).andExpect(status().isNotFound());
    }
}
