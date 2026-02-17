package com.dep.controllers;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import com.dep.entities.User;
import com.dep.services.UserService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setEmail("john.doe@example.com");
    }

    // ==================== getUserById Tests ====================

    @Test
    void getUserById_whenUserExists_expectOkResponseWithUser() {
        // Arrange
        Long userId = 1L;
        when(userService.findById(eq(userId))).thenReturn(Optional.of(testUser));

        // Act
        HttpResponse<User> response = userController.getUserById(userId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatus());
        assertTrue(response.getBody().isPresent());
        assertEquals(testUser, response.getBody().get());
        verify(userService, times(1)).findById(eq(userId));
    }

    @Test
    void getUserById_whenUserDoesNotExist_expectNotFoundResponse() {
        // Arrange
        Long userId = 999L;
        when(userService.findById(eq(userId))).thenReturn(Optional.empty());

        // Act
        HttpResponse<User> response = userController.getUserById(userId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatus());
        assertTrue(response.getBody().isEmpty());
        verify(userService, times(1)).findById(eq(userId));
    }

    @Test
    void getUserById_whenCalledWithAnyId_expectServiceInvocation() {
        // Arrange
        when(userService.findById(any())).thenReturn(Optional.of(testUser));

        // Act
        HttpResponse<User> response = userController.getUserById(5L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatus());
        verify(userService).findById(argThat(id -> id != null && id > 0));
    }

    @Test
    void getUserById_whenUserExistsWithDifferentIds_expectCorrectUserReturned() {
        // Arrange
        User anotherUser = new User();
        anotherUser.setId(2L);
        anotherUser.setFirstName("Jane");
        anotherUser.setLastName("Smith");
        anotherUser.setEmail("jane.smith@example.com");

        when(userService.findById(1L)).thenReturn(Optional.of(testUser));
        when(userService.findById(2L)).thenReturn(Optional.of(anotherUser));

        // Act
        HttpResponse<User> response1 = userController.getUserById(1L);
        HttpResponse<User> response2 = userController.getUserById(2L);

        // Assert
        assertEquals(testUser, response1.getBody().get());
        assertEquals(anotherUser, response2.getBody().get());
        assertEquals("John", response1.getBody().get().getFirstName());
        assertEquals("Jane", response2.getBody().get().getFirstName());
    }

    @Test
    void getUserById_whenServiceThrowsException_expectExceptionPropagated() {
        // Arrange
        Long userId = 1L;
        when(userService.findById(eq(userId))).thenThrow(new RuntimeException("Database connection failed"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> userController.getUserById(userId));
        verify(userService, times(1)).findById(eq(userId));
    }

    @Test
    void getUserById_whenCalledMultipleTimes_expectServiceCalledEachTime() {
        // Arrange
        when(userService.findById(any())).thenReturn(Optional.of(testUser));

        // Act
        userController.getUserById(1L);
        userController.getUserById(1L);
        userController.getUserById(1L);

        // Assert
        verify(userService, times(3)).findById(any());
    }

    @Test
    void getUserById_whenUserHasAllFieldsPopulated_expectAllFieldsInResponse() {
        // Arrange
        Long userId = 1L;
        when(userService.findById(eq(userId))).thenReturn(Optional.of(testUser));

        // Act
        HttpResponse<User> response = userController.getUserById(userId);

        // Assert
        User returnedUser = response.getBody().get();
        assertAll("User fields",
            () -> assertEquals(1L, returnedUser.getId()),
            () -> assertEquals("John", returnedUser.getFirstName()),
            () -> assertEquals("Doe", returnedUser.getLastName()),
            () -> assertEquals("john.doe@example.com", returnedUser.getEmail())
        );
    }

    @Test
    void getUserById_whenNullIdPassed_expectServiceCalledWithNull() {
        // Arrange
        when(userService.findById(isNull())).thenReturn(Optional.empty());

        // Act
        HttpResponse<User> response = userController.getUserById(null);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatus());
        verify(userService).findById(isNull());
    }
}
