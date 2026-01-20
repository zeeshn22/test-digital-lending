package com.digital_lending.loan_service.entity;

import java.time.LocalDateTime;

import com.digital_lending.loan_service.enums.LoanStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "loans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Double loanAmount;
    private Integer tenureMonths;
    private Double interestRate;
    @Enumerated(EnumType.STRING)
    private LoanStatus status;
    private LocalDateTime createdAt;
    private String reason;
}
