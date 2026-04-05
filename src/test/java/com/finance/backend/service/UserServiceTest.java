package com.finance.backend.service;

import com.finance.backend.dto.request.UpdateUserRequest;
import com.finance.backend.dto.response.UserResponse;
import com.finance.backend.entity.enums.Role;
import com.finance.backend.entity.enums.UserStatus;
import com.finance.backend.exception.DuplicateResourceException;
import com.finance.backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    @Order(1)
    @DisplayName("Get all users returns seeded users")
    void getAllUsers_shouldReturnSeededUsers() {
        List<UserResponse> users = userService.getAllUsers();
        assertFalse(users.isEmpty());
        assertTrue(users.size() >= 4);
    }

    @Test
    @Order(2)
    @DisplayName("Get user by email")
    void getUserByEmail_shouldReturnUser() {
        UserResponse user = userService.getUserByEmail("admin@finance.com");
        assertNotNull(user);
        assertEquals("Admin User", user.getName());
        assertEquals(Role.ADMIN, user.getRole());
    }

    @Test
    @Order(3)
    @DisplayName("Get user by non-existent email throws exception")
    void getUserByEmail_nonExistent_shouldThrow() {
        assertThrows(ResourceNotFoundException.class,
                () -> userService.getUserByEmail("nonexistent@test.com"));
    }

    @Test
    @Order(4)
    @DisplayName("Update user role")
    void updateUserRole_shouldUpdateSuccessfully() {
        UserResponse viewer = userService.getUserByEmail("viewer@finance.com");
        UserResponse updated = userService.updateUserRole(viewer.getId(), Role.ANALYST);
        assertEquals(Role.ANALYST, updated.getRole());
    }

    @Test
    @Order(5)
    @DisplayName("Update user status to inactive")
    void updateUserStatus_shouldDeactivate() {
        UserResponse viewer = userService.getUserByEmail("viewer@finance.com");
        UserResponse updated = userService.updateUserStatus(viewer.getId(), UserStatus.INACTIVE);
        assertEquals(UserStatus.INACTIVE, updated.getStatus());
    }

    @Test
    @Order(6)
    @DisplayName("Update user name")
    void updateUser_shouldUpdateName() {
        UserResponse viewer = userService.getUserByEmail("viewer@finance.com");
        UpdateUserRequest request = UpdateUserRequest.builder().name("Updated Name").build();
        UserResponse updated = userService.updateUser(viewer.getId(), request);
        assertEquals("Updated Name", updated.getName());
    }

    @Test
    @Order(7)
    @DisplayName("Update user with duplicate email throws exception")
    void updateUser_duplicateEmail_shouldThrow() {
        UserResponse viewer = userService.getUserByEmail("viewer@finance.com");
        UpdateUserRequest request = UpdateUserRequest.builder().email("admin@finance.com").build();
        assertThrows(DuplicateResourceException.class,
                () -> userService.updateUser(viewer.getId(), request));
    }

    @Test
    @Order(8)
    @DisplayName("Get non-existent user by ID throws exception")
    void getUserById_nonExistent_shouldThrow() {
        assertThrows(ResourceNotFoundException.class,
                () -> userService.getUserById(9999L));
    }
}
