package com.digital_lending.emi_service.dto;

import lombok.Builder;
import lombok.Data;

@Data 
@Builder
public class EmiResponseDto {
    private Long emiId;
    private Long loanId;
    private Double emiAmount;
    private Integer emiNumber;
    private Double outStandingAmount;
    private boolean isPaid;
}
