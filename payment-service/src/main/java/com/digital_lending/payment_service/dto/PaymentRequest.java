package com.digital_lending.payment_service.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private Long loanId;
    private Long emiId;
    private Double amountPaid;
    private String paymentMode;
}
