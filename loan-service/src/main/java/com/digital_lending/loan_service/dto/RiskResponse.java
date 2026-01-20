package com.digital_lending.loan_service.dto;

import lombok.Data;

@Data
public class RiskResponse {
    
    private boolean approved;
    private String reason;
}
