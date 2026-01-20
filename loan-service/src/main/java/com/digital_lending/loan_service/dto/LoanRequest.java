package com.digital_lending.loan_service.dto;

import lombok.Data;

@Data
public class LoanRequest {
    private Long userId;
    private Double loanAmount;
    private Integer tenureMonths;
}
