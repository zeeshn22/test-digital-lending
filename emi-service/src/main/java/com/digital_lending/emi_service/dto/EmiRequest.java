package com.digital_lending.emi_service.dto;

import lombok.Data;

@Data
public class EmiRequest {
    private Long loanId;
    private Double loanAmount;
    private Integer tenureMonths;
}
