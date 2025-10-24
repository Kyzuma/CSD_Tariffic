package com.restservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restservice.model.HsCode;
import com.restservice.model.HsHeading;
import com.restservice.model.HsCategory;
import com.restservice.service.HsCodeService;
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
public class HsCodeControllerTest {
    @Autowired
    private MockMvc mvc;

    @MockBean
    private HsCodeService hsCodeService;

    @MockBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAll_returnsList() throws Exception {
        HsCode x = new HsCode();
        // set minimal fields used by DTO
        // HsHeading is required for DTO -> mock a heading
        HsHeading h = new HsHeading();
        h.setHsCatCode("01");
        h.setHsHeadCode("0101");
        h.setDescription("Heading");
        // ensure heading has a category (service/ORM normally populates this); test
        // must set it
        HsCategory cat = new HsCategory();
        cat.setHsCatCode("01");
        cat.setDescription("Category");
        h.setHsCategory(cat);
        x.setHsCode("010101");
        x.setDescription("desc");
        x.setHsHeading(h);

        Mockito.when(hsCodeService.getAll()).thenReturn(List.of(x));

        mvc.perform(get("/hscodes/public")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].hscode").value("010101"));
    }

    @Test
    void getById_notFound() throws Exception {
        Mockito.when(hsCodeService.getById(anyString())).thenReturn(null);

        mvc.perform(get("/hscodes/public/doesnotexist")).andExpect(status().isNotFound());
    }
}
