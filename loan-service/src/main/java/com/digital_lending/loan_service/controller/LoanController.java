package com.digital_lending.loan_service.controller;


import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digital_lending.loan_service.dto.EmiResponseDTO;
import com.digital_lending.loan_service.dto.LoanRequest;
import com.digital_lending.loan_service.dto.UserResponse;
import com.digital_lending.loan_service.entity.Loan;
import com.digital_lending.loan_service.entity.LoanAudit;
import com.digital_lending.loan_service.repository.LoanAuditRepository;
import com.digital_lending.loan_service.service.LoanService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/loans")
@RequiredArgsConstructor
public class LoanController {
    private final LoanService loanService;
    private final LoanAuditRepository loanAuditRepository;
    @PostMapping("/apply")
    public Loan applyLoan(@RequestBody LoanRequest request) {
        System.out.println(">>>>> CONTROLLER HIT <<<<<");
        return loanService.applyLoan(request);
    }

    @PostMapping("/{loanId}/close")
    public void closeLoan(@PathVariable Long loanId) {
        loanService.closeLoan(loanId);
    }

    @GetMapping("/{loanId}")
    public Loan getLoanById(@PathVariable Long loanId) {
        return loanService.getLoanById(loanId);
    }

    @PutMapping("/{loanId}/approve")
    @PreAuthorize("hasRole('LOAN_MANAGER')")
    public Loan approveLoan(@PathVariable Long loanId) {
        return loanService.approveLoan(loanId);
    }

    @PutMapping("/{loanId}/reject")
    @PreAuthorize("hasRole('LOAN_MANAGER')")
    public Loan rejectLoan(@PathVariable Long loanId, @RequestParam String reason) {
    return loanService.rejectLoan(loanId, reason);
    }

    @PutMapping("/kyc/{userId}/verify")
    @PreAuthorize("hasRole('KYC_AGENT')")
    public UserResponse verifyKyc(@PathVariable Long userId) {
        return loanService.verifyKyc(userId);
    }

    @PostMapping("/{loanId}/generate-emi")
    @PreAuthorize("hasRole('LOAN_MANAGER')")
    public List<EmiResponseDTO> generateEmi(@PathVariable Long loanId) {
        return loanService.generateEmiSchedule(loanId);
    }

    @GetMapping("/{loanId}/audit")
    @PreAuthorize("hasAnyRole('USER','LOAN_MANAGER')")
    public List<LoanAudit> getLoanAudit(@PathVariable Long loanId){
        return loanAuditRepository.findByLoanIdOrderByPerformedAtAsc(loanId);
    }
}
