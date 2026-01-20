package com.digital_lending.loan_kyc_service.service;

import org.springframework.stereotype.Service;

import com.digital_lending.loan_kyc_service.dto.CreateUserRequest;
import com.digital_lending.loan_kyc_service.dto.UserResponse;
import com.digital_lending.loan_kyc_service.entity.User;
import com.digital_lending.loan_kyc_service.enums.KycStatus;
import com.digital_lending.loan_kyc_service.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public User createUser(CreateUserRequest request) {
        User user = User.builder()
                .userName(request.getUserName())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .aadhaarNumber(request.getAadhaarNumber())
                .panNumber(request.getPanNumber())
                .monthlyIncome(request.getMonthlyIncome())
                .kycStatus(KycStatus.PENDING)
                .createdAt(java.time.LocalDateTime.now())
                .build();
        return userRepository.save(user);
    }

    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public User completeKyc(Long userId){
        User user = getUser(userId);
        if (user.getKycStatus() != KycStatus.PENDING) {
           throw new RuntimeException("KYC already completed.");
        }
        if (user.getPanNumber().length() == 10 && user.getAadhaarNumber().length() == 12) {
            user.setKycStatus(KycStatus.VERIFIED);
            return userRepository.save(user);
        } else {
            user.setKycStatus(KycStatus.REJECTED);
            return userRepository.save(user);
        }
    }

    public User getByUsername(String username) {
        // TODO Auto-generated method stub
        return userRepository.findByUserName(username).orElseThrow(() -> new RuntimeException("User not found with username: " + username));
    }

    public User submitKyc(Long id) {
        User user = getUser(id);
        if (user.getKycStatus() != KycStatus.NOT_SUBMITTED) {
            throw new RuntimeException("KYC already submitted.");
        }
        user.setKycStatus(KycStatus.PENDING);
        return userRepository.save(user);
    }

    public UserResponse reviewKyc(Long id, boolean approve) {
        User user = getUser(id);
        if (user.getKycStatus() != KycStatus.PENDING) {
            throw new RuntimeException("KYC is not Pending");
        }
        if (approve) {
            user.setKycStatus(KycStatus.VERIFIED);
        } else {
            user.setKycStatus(KycStatus.REJECTED);
        }
        userRepository.save(user);
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .kycStatus(user.getKycStatus())
                .monthlyIncome(user.getMonthlyIncome())
                .build();
    }
    
}
