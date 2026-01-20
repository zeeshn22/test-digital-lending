package com.digital_lending.risk_service.dto;

import lombok.Data;

@Data
public class RiskRequest {
    private String fullName;
    private long userId;
    private double loanAmount;
    private Integer tenureMonths;
}
