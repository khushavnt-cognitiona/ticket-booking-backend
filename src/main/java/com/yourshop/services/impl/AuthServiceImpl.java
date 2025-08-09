package com.yourshop.services.impl;

import com.yourshop.dto.auth.AuthResponse;
import com.yourshop.dto.auth.LoginRequest;
import com.yourshop.dto.auth.RegisterRequest;
import com.yourshop.dto.user.UserDto;
import com.yourshop.entities.Role;
import com.yourshop.entities.User;
import com.yourshop.exceptions.BadRequestException;
import com.yourshop.mappers.UserMapper;
import com.yourshop.repositories.RoleRepository;
import com.yourshop.repositories.UserRepository;
import com.yourshop.security.JwtTokenProvider;
import com.yourshop.services.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;

    public AuthServiceImpl(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use");
        }
        Role userRole = roleRepository.findByName("ROLE_USER").orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(new HashSet<>())
                .build();
        user.getRoles().add(userRole);
        userRepository.save(user);
        org.springframework.security.core.userdetails.User springUser = new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(),
                user.getRoles().stream().map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority(r.getName())).toList());
        String access = jwtTokenProvider.generateAccessToken(springUser, new HashMap<>());
        String refresh = jwtTokenProvider.generateRefreshToken(springUser);
        return new AuthResponse(access, refresh, "Bearer");
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String access = jwtTokenProvider.generateAccessToken(userDetails, new HashMap<>());
        String refresh = jwtTokenProvider.generateRefreshToken(userDetails);
        return new AuthResponse(access, refresh, "Bearer");
    }

    @Override
    public UserDto me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) return null;
        User user = userRepository.findByEmail(ud.getUsername()).orElseThrow(() -> new BadRequestException("User not found"));
        return userMapper.toDto(user);
    }
}