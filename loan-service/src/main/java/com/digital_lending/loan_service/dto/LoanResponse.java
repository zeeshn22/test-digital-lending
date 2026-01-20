package com.digital_lending.loan_service.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoanResponse {
    private Long id;
    private Long userId;
    private Double loanAmount;
    private Integer tenureMonths;
    private Double interestRate;
    private String status;
    private String reason;
    private LocalDateTime createdAt;
}
