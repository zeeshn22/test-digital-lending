package com.digital_lending.emi_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digital_lending.emi_service.entity.EmiSchedule;

public interface EmiRepository extends JpaRepository<EmiSchedule, Long> {
    List<EmiSchedule> findByLoanId(Long loanId);
}
