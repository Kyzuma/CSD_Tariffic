package com.restservice.controller;

import com.restservice.model.HsCategory;
import com.restservice.service.HsCategoryService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HsCategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Import(com.restservice.config.SecurityTestConfig.class)
public class HsCategoryControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private HsCategoryService hsCategoryService;

    @Test
    void getAll_returnsList() throws Exception {
        HsCategory h = new HsCategory();
        Mockito.when(hsCategoryService.getAll()).thenReturn(List.of(h));
        mvc.perform(get("/hscategories/public")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getById_notFound() throws Exception {
        Mockito.when(hsCategoryService.getById(anyString())).thenReturn(null);
        mvc.perform(get("/hscategories/public/xx")).andExpect(status().isNotFound());
    }
}
