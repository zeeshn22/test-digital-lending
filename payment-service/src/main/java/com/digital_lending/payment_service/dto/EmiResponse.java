package com.digital_lending.payment_service.dto;

import lombok.Data;

@Data
public class EmiResponse {
    private Long id;
    private Double emiAmount;
    private Double outStandingAmount;
    private boolean paid;
}
