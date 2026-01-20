package com.digital_lending.loan_service.repository;



import org.springframework.data.jpa.repository.JpaRepository;

import com.digital_lending.loan_service.entity.Loan;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    // Optional<Loan> findByUserIdandStatus(Long userId, String status);
    
}
