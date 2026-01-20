package com.digital_lending.risk_service.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.digital_lending.risk_service.dto.RiskRequest;
import com.digital_lending.risk_service.dto.RiskResponse;
import com.digital_lending.risk_service.dto.UserResponse;
import com.digital_lending.risk_service.entity.RiskEntity;
import com.digital_lending.risk_service.repository.RiskRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RiskService {
    private final RestTemplate  restTemplate;
    private final RiskRepository riskRepository;
    public RiskResponse evaluateRisk(RiskRequest request){

        
        UserResponse userResponse = restTemplate.getForObject(
            "http://localhost:8081/users/" + request.getUserId(), UserResponse.class);


        if (!"VERIFIED".equalsIgnoreCase(userResponse.getKycStatus())) {
            return saveAndReject(request, userResponse, "KYC not verified");
        }


        double monthlyIncome = userResponse.getMonthlyIncome();
        double emi = request.getLoanAmount() / request.getTenureMonths();
            System.out.println("monthlyincome: " + monthlyIncome);
        int creditScore = generateMockCreditScore();

        boolean approved = true;
        String reason = "risk check passed";

        if(emi > 0.4 * monthlyIncome){
                approved = false;
                reason = "EMI exceeds 40% of monthly income";
        }else if (creditScore < 650) {
            approved = false;
            reason = "Credit score too low";
        }else if(request.getLoanAmount() > monthlyIncome * 20){
            approved = false;
            reason = "Loan amount exceeds limit";
        }

        

        RiskEntity riskEntity = RiskEntity.builder()
                .userId(request.getUserId())
                .loanAmount(request.getLoanAmount())
                .fullName(request.getFullName())
                .tenureMonths(request.getTenureMonths())
                .monthlyIncome(monthlyIncome)
                .creditScore(creditScore)
                .approved(approved)
                .reason(reason)
                .evaluatedAt(java.time.LocalDateTime.now())
                .build();
        riskRepository.save(riskEntity);

        return RiskResponse.builder()
                .fullName(request.getFullName())
                .approved(approved)
                .reason(reason)
                .build();
    }
    
    private RiskResponse saveAndReject(RiskRequest request, UserResponse userResponse, String reason) {
        RiskEntity riskEntity = RiskEntity.builder()
                .userId(request.getUserId())
                .fullName(request.getFullName())
                .loanAmount(request.getLoanAmount())
                .tenureMonths(request.getTenureMonths())
                .monthlyIncome(userResponse.getMonthlyIncome())
                .approved(false)
                .reason(reason)
                .evaluatedAt(java.time.LocalDateTime.now())
                .build();
        riskRepository.save(riskEntity);

        return RiskResponse.builder()
                .approved(false)
                .reason(reason)
                .build();
    }

    private int generateMockCreditScore(){
        return 600 + (int)(Math.random() * 201); // Generate credit score value between 600 and 800
    }

    
}


