package com.digital_lending.auth_service.dto;

import com.digital_lending.auth_service.enums.Role;

import lombok.Data;

@Data
public class RegisterRequest {
   
    private String username;
    private String password;
    private Role role;

}