package com.restservice.controller;

import com.restservice.model.Tax;
import com.restservice.repository.HsCodeRepository;
import com.restservice.service.TaxService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaxController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Import(com.restservice.config.SecurityTestConfig.class)
@WithMockUser
public class TaxControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private TaxService taxService;

    @MockBean
    private HsCodeRepository hsCodeRepository;

    @Test
    void getAllTaxes_returnsList() throws Exception {
        Tax t = new Tax();
        Mockito.when(taxService.getAll()).thenReturn(List.of(t));

        mvc.perform(get("/tax")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getTaxById_notFound() throws Exception {
        Mockito.when(taxService.getById(anyLong())).thenReturn(null);
        mvc.perform(get("/tax/999")).andExpect(status().isNotFound());
    }
}
