package com.digital_lending.risk_service.security;

import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.digital_lending.risk_service.dto.AuthResponse;
import com.digital_lending.risk_service.dto.LoginRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SecurityTokenProvider {
    private final RestTemplate restTemplate;
    private String cachedToken;
 
    public String getToken() {
        if (cachedToken == null) {
            cachedToken = fetchToken();
        }
        return cachedToken;
    }
 
    private String fetchToken(){
        Map<String, String> loginRequest = Map.of(
            "username", "risk-service",
            "password", "risk123"
        );
 
        AuthResponse res = restTemplate.postForObject(
            "http://localhost:8080/auth/login",
            loginRequest,
            AuthResponse.class
        );
        return res.getToken();
    }
}