package com.yourshop.controllers;

import com.yourshop.api.ApiResponse;
import com.yourshop.dto.auth.*;
import com.yourshop.dto.user.UserDto;
import com.yourshop.security.JwtTokenProvider;
import com.yourshop.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;

    public AuthController(AuthService authService, JwtTokenProvider jwtTokenProvider, UserDetailsService userDetailsService) {
        this.authService = authService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse tokens = authService.register(request);
        return ApiResponse.ok(tokens);
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse tokens = authService.login(request);
        return ApiResponse.ok(tokens);
    }

    @GetMapping("/me")
    public ApiResponse<UserDto> me() {
        return ApiResponse.ok(authService.me());
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        String username = jwtTokenProvider.getUsernameFromRefresh(request.getRefreshToken());
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String access = jwtTokenProvider.generateAccessToken(userDetails, new HashMap<>());
        AuthResponse response = new AuthResponse(access, request.getRefreshToken(), "Bearer");
        return ApiResponse.ok(response);
    }
}