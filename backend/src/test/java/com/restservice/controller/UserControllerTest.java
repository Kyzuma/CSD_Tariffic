package com.restservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.restservice.model.User;
import com.restservice.service.UserService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc; // ✅
import org.springframework.boot.test.mock.mockito.MockBean; // ✅
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false) // disable security filters for this slice test
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService; // Spring injects this mock into the controller

    private User user;
    private UUID userId;

    @BeforeEach
    void setUp() throws Exception {
        userId = UUID.randomUUID();
        user = new User("admin", "Alice");

        var idField = User.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(user, userId);

        var createdDateField = User.class.getDeclaredField("createdDate");
        createdDateField.setAccessible(true);
        createdDateField.set(user, LocalDateTime.now());
    }

    @Test
    void testCreateUser() throws Exception {
        Mockito.when(userService.create("admin", "Alice")).thenReturn(user);

        String json = """
                  { "type": "admin", "name": "Alice" }
                """;

        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.type").value("admin"))
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void testGetUser() throws Exception {
        Mockito.when(userService.get(userId)).thenReturn(user);

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.type").value("admin"))
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void testListUsers() throws Exception {
        Mockito.when(userService.list(any())).thenReturn(List.of(user));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(userId.toString()))
                .andExpect(jsonPath("$[0].type").value("admin"))
                .andExpect(jsonPath("$[0].name").value("Alice"));
    }

    @Test
    void testDeleteUser() throws Exception {
        Mockito.doNothing().when(userService).delete(userId);

        mockMvc.perform(delete("/users/{id}", userId))
                .andExpect(status().isNoContent());
    }
}
