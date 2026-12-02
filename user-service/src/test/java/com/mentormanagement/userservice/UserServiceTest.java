package com.mentormanagement.userservice;

import com.mentormanagement.userservice.entity.User;
import com.mentormanagement.userservice.exception.InvalidCredentialsException;
import com.mentormanagement.userservice.exception.UserNotFoundException;
import com.mentormanagement.userservice.repository.UserRepository;
import com.mentormanagement.userservice.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User("john", encoder.encode("Pass@123"), "john@example.com", "John Doe", User.Role.STUDENT);
        sampleUser.setId(1L);
    }

    // --- createUser ---

    @Test
    void createUser_success() {
        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        User result = userService.createUser("john", "Pass@123", "john@example.com", "John Doe",
                User.Role.STUDENT, null, null, "CS", "2nd Year");

        assertNotNull(result);
        assertEquals("john", result.getUsername());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_duplicateUsername_throwsException() {
        when(userRepository.existsByUsername("john")).thenReturn(true);

        assertThrows(RuntimeException.class, () ->
                userService.createUser("john", "Pass@123", "john@example.com", "John Doe",
                        User.Role.STUDENT, null, null, "CS", "2nd Year"));

        verify(userRepository, never()).save(any());
    }

    // --- authenticate ---

    @Test
    void authenticate_validCredentials_returnsUser() {
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(sampleUser));

        User result = userService.authenticate("john", "Pass@123");

        assertNotNull(result);
        assertEquals("john", result.getUsername());
    }

    @Test
    void authenticate_userNotFound_throwsException() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () ->
                userService.authenticate("unknown", "Pass@123"));
    }

    @Test
    void authenticate_wrongPassword_throwsException() {
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(sampleUser));

        assertThrows(InvalidCredentialsException.class, () ->
                userService.authenticate("john", "WrongPass"));
    }

    // --- findById ---

    @Test
    void findById_existingId_returnsUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        User result = userService.findById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void findById_notFound_throwsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.findById(99L));
    }

    // --- findAll ---

    @Test
    void findAll_returnsAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(sampleUser));

        List<User> result = userService.findAll();

        assertEquals(1, result.size());
    }

    // --- deleteUser ---

    @Test
    void deleteUser_callsRepository() {
        doNothing().when(userRepository).deleteById(1L);

        userService.deleteUser(1L);

        verify(userRepository).deleteById(1L);
    }

    // --- getUsersByRole ---

    @Test
    void getUsersByRole_returnsMatchingUsers() {
        when(userRepository.findByRole(User.Role.STUDENT)).thenReturn(List.of(sampleUser));

        List<User> result = userService.getUsersByRole(User.Role.STUDENT);

        assertEquals(1, result.size());
        assertEquals(User.Role.STUDENT, result.get(0).getRole());
    }
}
