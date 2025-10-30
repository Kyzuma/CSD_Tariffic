package com.restservice.controller;

import com.restservice.model.UserSavedTariffs;
import com.restservice.model.Tariff;
import com.restservice.model.HsCode;
import com.restservice.model.Country;
import com.restservice.service.UserSavedTariffsService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Import(SecurityTestConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser
public class UserSavedTariffsControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private UserSavedTariffsService service;

    @MockBean
    private JwtDecoder jwtDecoder;

    @Test
    void listByUser_returnsList() throws Exception {
        // Build a minimal nested Tariff -> HsCode + Countries to satisfy DTO conversion
        HsCode hs = new HsCode();
        hs.setHsCode("010101");

        Country origin = new Country();
        origin.setId(1L);
        origin.setName("Origin");
        origin.setIsocode("OR");

        Country dest = new Country();
        dest.setId(2L);
        dest.setName("Dest");
        dest.setIsocode("DS");

        Tariff t = new Tariff();
        t.setAppliesToAllHsCodes(false);
        t.getHsCodes().add(hs);
        t.setOriginCountry(origin);
        t.setDestinationCountry(dest);

        UserSavedTariffs u = new UserSavedTariffs();
        u.setTariff(t);

        Mockito.when(service.getByUUID(anyString())).thenReturn(List.of(u));

        mvc.perform(get("/usersavedtariffs?uuid=abc")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
