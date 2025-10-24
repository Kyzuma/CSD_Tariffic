package com.restservice.controller;

import com.restservice.model.HsHeading;
import com.restservice.service.HsHeadingService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;
import com.restservice.config.SecurityTestConfig;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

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
public class HsHeadingControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private HsHeadingService hsHeadingService;

    @MockBean
    private JwtDecoder jwtDecoder;

    @Test
    void getAll_returnsList() throws Exception {
        HsHeading h = new HsHeading();
        Mockito.when(hsHeadingService.getAll()).thenReturn(List.of(h));

        mvc.perform(get("/hsheadings/public")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getById_notFound() throws Exception {
        Mockito.when(hsHeadingService.getById(anyString(), anyString())).thenReturn(null);
        mvc.perform(get("/hsheadings/public/01/999")).andExpect(status().isNotFound());
    }
}
