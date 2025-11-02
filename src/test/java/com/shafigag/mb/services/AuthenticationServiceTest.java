package com.shafigag.mb.services;

import com.shafigag.mb.data.dto.AuthResponse;
import com.shafigag.mb.data.dto.CreateUserRequest;
import com.shafigag.mb.data.dto.LoginRequest;
import com.shafigag.mb.data.entities.Role;
import com.shafigag.mb.data.entities.User;
import com.shafigag.mb.data.repos.UserRepository;
import com.shafigag.mb.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthenticationService authenticationService;

    private User user;
    private CreateUserRequest createUserRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUserName("testuser");
        user.setPassword("encodedPassword");
        user.setRole(Role.USER);

        createUserRequest = new CreateUserRequest();
        createUserRequest.setUserName("testuser");
        createUserRequest.setPassword("password123");

        loginRequest = new LoginRequest();
        loginRequest.setUserName("testuser");
        loginRequest.setPassword("password123");
    }

    @Test
    void testRegister_Success() {
        when(userRepository.findByUserName("testuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtTokenProvider.generateToken(user)).thenReturn("jwt-token");

        AuthResponse result = authenticationService.register(createUserRequest);

        assertNotNull(result);
        assertEquals("jwt-token", result.getToken());
        assertEquals("Bearer", result.getType());
        assertEquals(1L, result.getUserId());
        assertEquals("testuser", result.getUserName());
        assertEquals("USER", result.getRole());
        verify(userRepository).findByUserName("testuser");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
        verify(jwtTokenProvider).generateToken(user);
    }

    @Test
    void testRegister_UsernameAlreadyExists() {
        when(userRepository.findByUserName("testuser")).thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authenticationService.register(createUserRequest);
        });

        assertEquals("Username already exists", exception.getMessage());
        verify(userRepository).findByUserName("testuser");
        verify(userRepository, never()).save(any());
        verify(jwtTokenProvider, never()).generateToken(any());
    }

    @Test
    void testRegister_DefaultRoleIsUser() {
        when(userRepository.findByUserName("testuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            return savedUser;
        });
        when(jwtTokenProvider.generateToken(any(User.class))).thenReturn("jwt-token");

        AuthResponse result = authenticationService.register(createUserRequest);

        assertNotNull(result);
        verify(userRepository).save(argThat(u -> u.getRole() == Role.USER));
    }

    @Test
    void testLogin_Success() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRepository.findByUserName("testuser")).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateToken(user)).thenReturn("jwt-token");

        AuthResponse result = authenticationService.login(loginRequest);

        assertNotNull(result);
        assertEquals("jwt-token", result.getToken());
        assertEquals("Bearer", result.getType());
        assertEquals(1L, result.getUserId());
        assertEquals("testuser", result.getUserName());
        assertEquals("USER", result.getRole());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByUserName("testuser");
        verify(jwtTokenProvider).generateToken(user);
    }

    @Test
    void testLogin_InvalidCredentials() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        assertThrows(BadCredentialsException.class, () -> {
            authenticationService.login(loginRequest);
        });

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, never()).findByUserName(anyString());
        verify(jwtTokenProvider, never()).generateToken(any());
    }

    @Test
    void testLogin_UserNotFoundAfterAuthentication() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRepository.findByUserName("testuser")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            authenticationService.login(loginRequest);
        });

        assertTrue(exception.getMessage().contains("User not found with username: testuser"));
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByUserName("testuser");
        verify(jwtTokenProvider, never()).generateToken(any());
    }
}

