package com.digital_lending.loan_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmiRequest {
    private Long loanId;
    private Double loanAmount;
    private Integer tenureMonths;
}
