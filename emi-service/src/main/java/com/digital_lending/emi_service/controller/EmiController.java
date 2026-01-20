package com.digital_lending.emi_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digital_lending.emi_service.dto.EmiResponseDto;
import com.digital_lending.emi_service.entity.EmiSchedule;
import com.digital_lending.emi_service.service.EmiService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/emis")
@RequiredArgsConstructor
public class EmiController {
    private final EmiService emiService;
    @PostMapping("/generate")
        public List<EmiResponseDto> generateEmiSchedule(@RequestBody com.digital_lending.emi_service.dto.EmiRequest request) {
            List<EmiSchedule> schedules = emiService.generateSchedule(request);
            return schedules.stream()
            .map(this::mapToDto)
            .toList();
        }

    @GetMapping("/loan/{loanId}")
        public List<EmiSchedule> getEmiSchedulesByLoanId(@PathVariable Long loanId) {
            return emiService.getEmiSchedulesByLoanId(loanId);
        }

    @GetMapping("/{emiId}")
        public EmiSchedule getEmiScheduleById(@PathVariable Long emiId) {
            return emiService.getEmiScheduleById(emiId);
        }
    
    @PostMapping("/mark-paid/{emiId}")
        public EmiSchedule markEmiAsPaid(@PathVariable Long emiId) {
            return emiService.markEmiAsPaid(emiId);
        }
    
    @PostMapping("/apply-payment/{emiId}")
        public EmiSchedule applyExtraPayment(@PathVariable Long emiId, @RequestParam Double amountPaid) {
            return emiService.applyPayment(emiId, amountPaid);
        }
    
    @GetMapping("/loan/{loanId}/all-paid")
        public boolean areAllPaid(@PathVariable Long loanId) {
            return emiService.areAllPaid(loanId);
        }
    
        public EmiResponseDto mapToDto(EmiSchedule emi) {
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
