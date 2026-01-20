package com.digital_lending.loan_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RiskRequest {
    private String fullName;
    private long userId;
    private double loanAmount;
    private Integer tenureMonths;
}
