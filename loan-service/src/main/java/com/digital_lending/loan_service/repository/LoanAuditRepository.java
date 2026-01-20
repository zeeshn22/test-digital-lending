package com.digital_lending.loan_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digital_lending.loan_service.entity.LoanAudit;

public interface LoanAuditRepository extends JpaRepository<LoanAudit,Long>{
    List<LoanAudit> findByLoanIdOrderByPerformedAtAsc(Long loanId);
}
