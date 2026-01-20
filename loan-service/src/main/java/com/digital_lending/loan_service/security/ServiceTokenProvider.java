package com.digital_lending.loan_service.security;

import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.digital_lending.loan_service.dto.AuthResponse;

@Component
public class ServiceTokenProvider {
    private final RestTemplate restTemplate = new RestTemplate();


    
    private String cachedToken;
    public String getToken(){
        if(cachedToken == null){
            cachedToken = login();
        }
        return cachedToken;
    }

    private String login(){
        Map<String, String> loginRequest = Map.of(
            "username", "loan-service",
            "password", "loan123"
        );
        AuthResponse res = restTemplate.postForObject("http://localhost:8080/auth/login", loginRequest, AuthResponse.class);
        return res.getToken();
    }
}
