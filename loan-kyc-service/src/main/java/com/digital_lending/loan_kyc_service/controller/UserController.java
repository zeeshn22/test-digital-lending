package com.digital_lending.loan_kyc_service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digital_lending.loan_kyc_service.dto.CreateUserRequest;
import com.digital_lending.loan_kyc_service.dto.UserResponse;
import com.digital_lending.loan_kyc_service.entity.User;
import com.digital_lending.loan_kyc_service.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private UserResponse mapToUserResponse(User user){
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .kycStatus(user.getKycStatus())
                .monthlyIncome(user.getMonthlyIncome())
                .build();
    }
    private final UserService userService;

    @PostMapping
    public UserResponse createUser(@RequestBody CreateUserRequest request){
        User user = userService.createUser(request);
        return mapToUserResponse(user);
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id){
        User user = userService.getUser(id);
        return mapToUserResponse(user);
    }

    @PutMapping("review/{id}")
    @PreAuthorize("hasRole('KYC_AGENT')")
    public UserResponse review(@PathVariable Long id, @RequestParam boolean approve){
        return userService.reviewKyc(id, approve);
    }

    @GetMapping("{id}/kyc-status")
    public String getKycStatus(@PathVariable Long id){
       return userService.getUser(id).getKycStatus().name();
    }

    @GetMapping("/by-username/{username}")
    public User getByUsername(@PathVariable String username){
       return userService.getByUsername(username);
    }
    @PostMapping("{id}/submit-kyc")
    @PreAuthorize("hasRole('USER')")
    public UserResponse submitKyc(@PathVariable Long id){
        return mapToUserResponse(userService.submitKyc(id));
    }

    
}

