package com.digital_lending.loan_kyc_service.entity;

import java.time.LocalDateTime;

import com.digital_lending.loan_kyc_service.enums.KycStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Entity
@Table(name = "users", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email"),
    @UniqueConstraint(columnNames = "panNumber"),
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fullName;
    @Column(name = "user_name", unique = true, nullable = false)
    private String userName;
    private String email;
    private String phoneNumber;
    private String aadhaarNumber;
    private String panNumber;
    private Double monthlyIncome;

    @Enumerated(EnumType.STRING)
    private KycStatus kycStatus;
    private LocalDateTime createdAt;

}
