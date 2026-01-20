
package com.digital_lending.payment_service.service;

import java.time.LocalDateTime;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.digital_lending.payment_service.dto.EmiResponse;
import com.digital_lending.payment_service.dto.LoanResponse;
import com.digital_lending.payment_service.dto.PaymentRequest;
import com.digital_lending.payment_service.entity.PaymentTransaction;
import com.digital_lending.payment_service.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final RestTemplate restTemplate;
    private final com.digital_lending.payment_service.security.ServiceTokenProvider serviceTokenProvider;

    public PaymentTransaction payEmi(PaymentRequest request) {
        
        LoanResponse loan = restTemplate.getForObject(
            "http://localhost:8082/loans/" + request.getLoanId(),
            LoanResponse.class
        );
        if (!"ACTIVE".equalsIgnoreCase(loan.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Loan is not active");
        }
    
        // Basic required checks (consider Bean Validation on DTO)
        if (request.getLoanId() == null || request.getEmiId() == null || request.getAmountPaid() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "loanId, emiId, and amountPaid are required");
        }

        // 1) Fetch EMI details from EMI service
        EmiResponse emi;
        try {
            emi = restTemplate.getForObject(
                "http://localhost:8084/emis/" + request.getEmiId(),
                EmiResponse.class
            );
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "EMI not found: " + request.getEmiId(), e);
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(e.getStatusCode(), "EMI service error: " + e.getResponseBodyAsString(), e);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "EMI service unreachable", e);
        }

        if (emi == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "EMI not found: " + request.getEmiId());
        }

        // 2) Business validations
        if (emi.isPaid()) {
            // This is the source of your 409; it's correct behavior if already paid
            throw new ResponseStatusException(HttpStatus.CONFLICT, "EMI already paid");
        }
        // Use the REAL '<' operator; not an HTML entity
        if (request.getAmountPaid() < emi.getEmiAmount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient amount paid");
        }

        // 3) Mark EMI as paid in EMI service: POST /emis/mark-paid/{emiId}
        try {
           HttpHeaders headers = new HttpHeaders();
              headers.setBearerAuth(serviceTokenProvider.getToken());
              HttpEntity<Void>entity = new HttpEntity<>(headers);
           restTemplate.exchange(
               "http://localhost:8084/emis/apply-payment/" + request.getEmiId() + "?amountPaid=" + request.getAmountPaid(),
               HttpMethod.POST,
               entity,
               Void.class
           );
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(e.getStatusCode(), "Failed to mark EMI paid: " + e.getResponseBodyAsString(), e);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "EMI service unreachable while marking paid", e);
        }
    

    // 4) Persist payment transaction
    PaymentTransaction paymentTransaction = PaymentTransaction.builder()
            .loanId(request.getLoanId())
            .emiId(request.getEmiId())
            .amountPaid(request.getAmountPaid())
            .paymentMode(request.getPaymentMode())
            .paymentDate(LocalDateTime.now())
            .status("SUCCESS")
            .build();

    PaymentTransaction savedTransaction = paymentRepository.save(paymentTransaction);

    // 5) Check if all EMIs are paid and close loan if necessary
    try {
        Boolean allPaid = restTemplate.getForObject(
            "http://localhost:8084/emis/loan/" + request.getLoanId() + "/all-paid",
            Boolean.class
        );

        if (Boolean.TRUE.equals(allPaid)) {
            restTemplate.postForEntity(
                "http://localhost:8082/loans/" + request.getLoanId() + "/close",
                null,
                Void.class
            );
        }
    } catch (Exception e) {
        // Log the error but don't fail the payment transaction
        // Payment was successful, loan closure is a separate concern
    }

    return savedTransaction;

    }
}
