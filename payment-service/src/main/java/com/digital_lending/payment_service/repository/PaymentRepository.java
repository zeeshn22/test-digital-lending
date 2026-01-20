package com.digital_lending.payment_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digital_lending.payment_service.entity.PaymentTransaction;

public interface PaymentRepository extends JpaRepository<PaymentTransaction, Long> {
    
}
