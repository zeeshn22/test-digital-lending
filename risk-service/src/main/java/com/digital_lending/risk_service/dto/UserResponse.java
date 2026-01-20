package com.digital_lending.risk_service.dto;

import lombok.Data;

@Data
public class UserResponse {
    private String fullName;
    private long userId;
    private double monthlyIncome;
    private String kycStatus;
}
