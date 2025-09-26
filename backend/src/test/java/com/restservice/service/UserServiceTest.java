package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.restservice.model.User;
import com.restservice.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User user;
    private UUID userId;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        userId = UUID.randomUUID();
        user = new User("admin", "Alice");
        // Set id via reflection for testing
        java.lang.reflect.Field idField = User.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(user, userId);
    }

    @Test
  void testCreateUserSuccess() {
    when(userRepository.findByName("Alice")).thenReturn(Optional.empty());
    when(userRepository.save(any(User.class))).thenReturn(user);

    User created = userService.create("admin", "Alice");
    assertEquals("admin", created.getType());
    assertEquals("Alice", created.getName());
    assertEquals(userId, created.getId());
  }

    @Test
  void testCreateUserDuplicateName() {
    when(userRepository.findByName("Alice")).thenReturn(Optional.of(user));
    Exception ex =
        assertThrows(IllegalArgumentException.class, () -> userService.create("admin", "Alice"));
    assertTrue(ex.getMessage().contains("User name already exists"));
  }

    @Test
  void testGetUserSuccess() {
    when(userRepository.findById(userId)).thenReturn(Optional.of(user));
    User found = userService.get(userId);
    assertEquals(userId, found.getId());
    assertEquals("Alice", found.getName());
  }

    @Test
  void testGetUserNotFound() {
    when(userRepository.findById(userId)).thenReturn(Optional.empty());
    Exception ex = assertThrows(IllegalArgumentException.class, () -> userService.get(userId));
    assertTrue(ex.getMessage().contains("User not found"));
  }

    @Test
  void testListUsersAll() {
    when(userRepository.findAll()).thenReturn(List.of(user));
    List<User> users = userService.list(null);
    assertEquals(1, users.size());
    assertEquals("Alice", users.get(0).getName());
  }

    @Test
  void testListUsersByType() {
    when(userRepository.findByType("admin")).thenReturn(List.of(user));
    List<User> users = userService.list("admin");
    assertEquals(1, users.size());
    assertEquals("admin", users.get(0).getType());
  }

    @Test
    void testDeleteUser() {
        doNothing().when(userRepository).deleteById(userId);
        assertDoesNotThrow(() -> userService.delete(userId));
        verify(userRepository, times(1)).deleteById(userId);
    }
}
