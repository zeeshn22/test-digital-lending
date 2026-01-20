package com.digital_lending.payment_service.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.digital_lending.payment_service.dto.PaymentRequest;
import com.digital_lending.payment_service.entity.PaymentTransaction;
import com.digital_lending.payment_service.service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/pay-emi")
    public PaymentTransaction pay(@RequestBody PaymentRequest request) {
        return paymentService.payEmi(request);
    }
}
