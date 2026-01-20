package com.digital_lending.loan_service.service;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.digital_lending.loan_service.dto.EmiRequest;
import com.digital_lending.loan_service.dto.EmiResponseDTO;
import com.digital_lending.loan_service.dto.LoanRequest;
import com.digital_lending.loan_service.dto.LoanResponse;
import com.digital_lending.loan_service.dto.RiskRequest;
import com.digital_lending.loan_service.dto.RiskResponse;
import com.digital_lending.loan_service.dto.UserResponse;
import com.digital_lending.loan_service.entity.Loan;
import com.digital_lending.loan_service.entity.LoanAudit;
import com.digital_lending.loan_service.enums.LoanStatus;
import com.digital_lending.loan_service.repository.LoanAuditRepository;
import com.digital_lending.loan_service.repository.LoanRepository;
import com.digital_lending.loan_service.security.ServiceTokenProvider;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoanService {
    private final LoanRepository loanRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ServiceTokenProvider ServiceTokenProvider;
    
    private final com.digital_lending.loan_service.client.UserClient userClient;
    private final LoanAuditRepository loanAuditRepository;
    public Loan applyLoan(LoanRequest request){
        
        Long userId = request.getUserId();
        Loan loan = Loan.builder()
                .userId(userId)
                .loanAmount(request.getLoanAmount())
                .tenureMonths(request.getTenureMonths())
                .interestRate(12.5)
                .status(com.digital_lending.loan_service.enums.LoanStatus.APPLIED)
                .createdAt(java.time.LocalDateTime.now())
                .build();
            loan = loanRepository.save(loan);

        RiskRequest riskRequest = RiskRequest.builder()
                .userId(request.getUserId())
                .loanAmount(request.getLoanAmount())
                .tenureMonths(request.getTenureMonths())
                .build();

        try{
        HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setBearerAuth(ServiceTokenProvider.getToken());
        HttpEntity<RiskRequest> entity = new HttpEntity<>(riskRequest, headers);
        ResponseEntity<RiskResponse> response = restTemplate.exchange(
            "http://localhost:8083/risk/evaluate",
            HttpMethod.POST,
            entity,
            RiskResponse.class
        );
        }
        catch(HttpClientErrorException e){
            System.out.println("Risk service error: " + e.getStatusCode());
            System.out.println("Response body: " + e.getResponseBodyAsString());
            throw e;

        }
        audit(loan.getId(), "APPLIED", "Loan Applied By User");
        
        return loanRepository.save(loan);
    }
    public Loan approveLoan(Long loanId){
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with id: " + loanId));
        if (loan.getStatus() != LoanStatus.APPLIED) {
            throw new IllegalStateException("Loan not in APPLIED state");
        }
        RiskRequest request = RiskRequest.builder()
                .userId(loan.getUserId())
                .loanAmount(loan.getLoanAmount())
                .tenureMonths(loan.getTenureMonths())
                .build();
        RiskResponse response = restTemplate.postForObject(
            "http://localhost:8083/risk/evaluate",
            request,
            RiskResponse.class
        );
        if (!response.isApproved()) {
           loan.setStatus(LoanStatus.REJECTED);
           loan.setReason(response.getReason());
           return loanRepository.save(loan);
        }
        loan.setStatus(LoanStatus.APPROVED);
        
        return loanRepository.save(loan);
    }
    public Loan rejectLoan(Long loanId, String reason){
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with id: " + loanId));
        loan.setStatus((LoanStatus.REJECTED));
        loan.setReason(reason);
        
        return loanRepository.save(loan);
    }
    public void closeLoan(Long loanId){
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with id: " + loanId));
        loan.setStatus(LoanStatus.CLOSED);
        loanRepository.save(loan);
        audit(loanId, "CLOSED", "LOan Closed");
    }
    public Loan getLoanById(Long loanId){
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with id: " + loanId));
    }

    public UserResponse verifyKyc(Long userId) {
        restTemplate.put("http://localhost:8081/users/" + userId + "/kyc", null);
        return restTemplate.getForObject("http://localhost:8081/users/" + userId, UserResponse.class);
    }

    public List<EmiResponseDTO> generateEmiSchedule(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with id: " + loanId));
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new IllegalStateException("Loan not in APPROVED state");
        }
        EmiRequest emiRequest = EmiRequest.builder()
                .loanId(loan.getId())
                .loanAmount(loan.getLoanAmount())
                .tenureMonths(loan.getTenureMonths())
                .build();
        ResponseEntity<List<EmiResponseDTO>> response = restTemplate.exchange(
            "http://localhost:8084/emis/generate",
            HttpMethod.POST,
            new HttpEntity<>(emiRequest),
            new org.springframework.core.ParameterizedTypeReference<List<EmiResponseDTO>>() {}
        );
            loan.setStatus(LoanStatus.ACTIVE);
            loanRepository.save(loan);
       return response.getBody();
    }

    private void audit(
        Long loanId,
        String action,
        String remarks
    )
    {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : "SYSTEM";
        String role = auth != null ? auth.getAuthorities().iterator().next().getAuthority(): "SYSTEM";
        LoanAudit audit = LoanAudit.builder()
        .loanId(loanId)
        .action(action)
        .performedBy(role)
        .remarks(remarks)
        .performedAt(LocalDateTime.now())
        .build();
        loanAuditRepository.save(audit);
    }
 
}
