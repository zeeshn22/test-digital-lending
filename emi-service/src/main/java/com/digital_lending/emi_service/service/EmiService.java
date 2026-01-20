package com.digital_lending.emi_service.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.digital_lending.emi_service.dto.EmiRequest;
import com.digital_lending.emi_service.dto.EmiResponseDto;
import com.digital_lending.emi_service.entity.EmiSchedule;
import com.digital_lending.emi_service.repository.EmiRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmiService {
    
    private final EmiRepository emiRepository;

    private static final double ANNUAL_INTEREST_RATE = 0.10; // 10% annual interest rate

    public List<EmiSchedule> generateSchedule(EmiRequest request){
        
        double monthlyInterestRate = ANNUAL_INTEREST_RATE / 12 / 100;
        double loanAmount = request.getLoanAmount();
        int tenureMonths = request.getTenureMonths();
        double outStandingAmount = loanAmount;
        double emiAmount = calculateEmi(loanAmount, monthlyInterestRate, tenureMonths);
        List<EmiSchedule> scheduleList = new java.util.ArrayList<>();
        
        for (int i = 1; i <= tenureMonths; i++) {
            double interestComponent = outStandingAmount * monthlyInterestRate;
            double principalComponent = emiAmount - interestComponent;
            outStandingAmount -= principalComponent;
            
            EmiSchedule schedule = EmiSchedule.builder()
                    .loanId(request.getLoanId())
                    .emiNumber(i)
                    .emiAmount(Math.round(emiAmount * 100.0) / 100.0)
                    .principalComponent(Math.round(principalComponent * 100.0) / 100.0)
                    .interestComponent(Math.round(interestComponent * 100.0) / 100.0)
                    .outStandingAmount(Math.round(outStandingAmount * 100.0) / 100.0)
                    .dueDate(java.time.LocalDate.now().plusMonths(i))
                    .paid(false)
                    .build();

            scheduleList.add(schedule);
        }

        return emiRepository.saveAll(scheduleList);
    }
        private Double calculateEmi(double principal, double monthlyInterestRate, int tenureMonths) {
            return (principal * monthlyInterestRate * Math.pow(1 + monthlyInterestRate, tenureMonths))
                    / (Math.pow(1 + monthlyInterestRate, tenureMonths) - 1);
    }

    public List<EmiSchedule> getEmiSchedulesByLoanId(Long loanId) {
        return emiRepository.findByLoanId(loanId);
    }

    public EmiSchedule getEmiScheduleById(Long emiId) {
        return emiRepository.findById(emiId)
                .orElseThrow(() -> new RuntimeException("EMI Schedule not found with id: " + emiId));
    }

    public EmiSchedule markEmiAsPaid(Long emiId) {
        EmiSchedule emiSchedule = getEmiScheduleById(emiId);
        emiSchedule.setPaid(true);
        return emiRepository.save(emiSchedule);
    }
public EmiSchedule applyPayment(Long emiId, Double amountPaid){
    EmiSchedule emi = getEmiScheduleById(emiId);
        if (emi.isPaid()) {
            emi.setPaid(true);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "EMI already paid");
        }
        double outStandingAmount = emi.getOutStandingAmount() - amountPaid;
        if (outStandingAmount<=0) {
            emi.setOutStandingAmount(0.0);
            emi.setPaid(true);
        }else{
            emi.setOutStandingAmount(outStandingAmount);
        }
        return emiRepository.save(emi);
    }   
    public boolean areAllPaid(Long loanId) {
    // TODO Auto-generated method stub
    return emiRepository.findByLoanId(loanId).stream().allMatch(EmiSchedule::isPaid);
    }

    private EmiResponseDto mapToDto(EmiSchedule emi) {
        return EmiResponseDto.builder()
                .emiId(emi.getId())
                .loanId(emi.getLoanId())
                .emiNumber(emi.getEmiNumber())
                .emiAmount(emi.getEmiAmount())
                .outStandingAmount(emi.getOutStandingAmount())
                .isPaid(emi.isPaid())
                .build();
    }
}



