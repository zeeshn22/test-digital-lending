package com.digital_lending.loan_kyc_service.dto;

import lombok.Data;

@Data
public class CreateUserRequest {
    private String userName;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String aadhaarNumber;
    private String panNumber;
    private Double monthlyIncome;
}
