package com.digital_lending.auth_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.digital_lending.auth_service.dto.AuthResponse;
import com.digital_lending.auth_service.dto.RegisterRequest;
import com.digital_lending.auth_service.entity.AuthUser;

import com.digital_lending.auth_service.repository.authRepository;

import lombok.RequiredArgsConstructor;
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final authRepository authRepository;
    private final PasswordEncoder  passwordEncoder;
    private final com.digital_lending.auth_service.security.JwtUtil jwtUtil;
    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest registerRequest){
        AuthUser user = AuthUser.builder()
                .username(registerRequest.getUsername())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .role(registerRequest.getRole())
                .build();
        authRepository.save(user);
        return "User registered successfully";
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody com.digital_lending.auth_service.dto.LoginRequest loginRequest) {
        AuthUser user = authRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found")); 
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
            
        }
        String token  =  jwtUtil.generateToken(
            user.getUsername(),
            user.getRole().name()
        );
        return ResponseEntity.ok(new AuthResponse(token));
    }
}

