package com.yourshop.services;

import com.yourshop.dto.auth.LoginRequest;
import com.yourshop.dto.auth.RegisterRequest;
import com.yourshop.entities.Role;
import com.yourshop.entities.User;
import com.yourshop.mappers.UserMapper;
import com.yourshop.repositories.RoleRepository;
import com.yourshop.repositories.UserRepository;
import com.yourshop.security.JwtTokenProvider;
import com.yourshop.services.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceImplTest {

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private JwtTokenProvider jwtTokenProvider;
    private UserMapper userMapper;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        roleRepository = mock(RoleRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        authenticationManager = mock(AuthenticationManager.class);
        jwtTokenProvider = mock(JwtTokenProvider.class);
        userMapper = mock(UserMapper.class);
        authService = new AuthServiceImpl(userRepository, roleRepository, passwordEncoder, authenticationManager, jwtTokenProvider, userMapper);
    }

    @Test
    void register_shouldCreateUserAndReturnTokens() {
        RegisterRequest req = new RegisterRequest();
        req.setName("John");
        req.setEmail("john@example.com");
        req.setPassword("secret123");
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(Role.builder().id(1L).name("ROLE_USER").build()));
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(jwtTokenProvider.generateAccessToken(any(UserDetails.class), anyMap())).thenReturn("access");
        when(jwtTokenProvider.generateRefreshToken(any(UserDetails.class))).thenReturn("refresh");

        var resp = authService.register(req);
        assertNotNull(resp);
        assertEquals("access", resp.getAccessToken());
        assertEquals("refresh", resp.getRefreshToken());
    }

    @Test
    void login_shouldReturnTokens() {
        LoginRequest req = new LoginRequest();
        req.setEmail("john@example.com");
        req.setPassword("secret123");
        when(jwtTokenProvider.generateAccessToken(any(UserDetails.class), anyMap())).thenReturn("access");
        when(jwtTokenProvider.generateRefreshToken(any(UserDetails.class))).thenReturn("refresh");

        var resp = authService.login(req);
        assertNotNull(resp);
        assertEquals("access", resp.getAccessToken());
        assertEquals("refresh", resp.getRefreshToken());
    }
}