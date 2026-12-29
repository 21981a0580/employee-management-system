package com.siva.ems.service;

import com.siva.ems.dto.Dtos.*;
import com.siva.ems.entity.User;
import com.siva.ems.exception.DuplicateResourceException;
import com.siva.ems.exception.ResourceNotFoundException;
import com.siva.ems.repository.UserRepository;
import com.siva.ems.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.email())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        User user = new User(
                req.fullName().trim(),
                req.email().trim().toLowerCase(),
                passwordEncoder.encode(req.password()),
                "USER"
        );
        user = userRepository.save(user);
        String token = jwtService.generateToken(user.getEmail(), Map.of("role", user.getRole(), "userId", user.getId()));
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email().trim().toLowerCase(), req.password())
        );
        User user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String token = jwtService.generateToken(user.getEmail(), Map.of("role", user.getRole(), "userId", user.getId()));
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    public AuthResponse me(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return new AuthResponse(null, user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }
}
