package com.digital_lending.payment_service.security;

import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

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
            "username", "payment-service",
            "password", "payment123"
        );
        Map res = restTemplate.postForObject("http://localhost:8080/auth/login", loginRequest, Map.class);
        return (String) res.get("token");
    }
}
