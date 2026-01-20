package com.digital_lending.loan_kyc_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.digital_lending.loan_kyc_service.entity.User;

@Repository
public interface UserRepository  extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPanNumber(String panNumber);
    Optional<User> findByUserName(String username);
}
