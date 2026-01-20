package com.digital_lending.loan_service.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.digital_lending.loan_service.dto.UserResponse;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserClient {
    private final RestTemplate restTemplate;
    public Long getUserByUserName(String username) {
        UserResponse user = restTemplate.getForObject("http://localhost:8081/users/by-username/" + username, UserResponse.class);
        return user.getId();
    }
}
