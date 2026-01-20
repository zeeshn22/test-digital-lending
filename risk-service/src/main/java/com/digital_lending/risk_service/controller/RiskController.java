package com.digital_lending.risk_service.controller;

import java.net.http.HttpHeaders;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.digital_lending.risk_service.dto.RiskRequest;
import com.digital_lending.risk_service.dto.RiskResponse;
import com.digital_lending.risk_service.service.RiskService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/risk")
@RequiredArgsConstructor
public class RiskController {
    private final RiskService riskService;
    @PostMapping("/evaluate")
    public RiskResponse evaluate(@RequestBody RiskRequest request) {
        
        return riskService.evaluateRisk(request);
    }
}
