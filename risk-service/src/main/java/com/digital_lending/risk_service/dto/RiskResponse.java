package com.digital_lending.risk_service.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class RiskResponse {
    private String fullName;
    private boolean approved;
    private String reason;
}
