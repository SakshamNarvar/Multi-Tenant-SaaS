package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.PaymentCreateRequest;
import com.nstrange.saasmonolith.dto.PaymentCheckoutResponse;
import com.nstrange.saasmonolith.dto.PaymentResponse;
import com.nstrange.saasmonolith.dto.VerifyCheckoutRequest;
import com.nstrange.saasmonolith.service.PaymentService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/payment/v1")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<PaymentCheckoutResponse> createPayment(Authentication authentication,
                                                                 @Valid @RequestBody PaymentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.createPayment(authentication.getName(), request.getInvoice()));
    }

    @PostMapping("/{id}/verify")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<Void> verifyCheckout(Authentication authentication, @PathVariable UUID id,
                                               @Valid @RequestBody VerifyCheckoutRequest request) {
        paymentService.verifyCheckout(authentication.getName(), id, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        log.info("Fetching all payments");
        List<PaymentResponse> payments = paymentService.getAllPayments();
        return ResponseEntity.status(HttpStatus.OK).body(payments);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<PaymentResponse> getPayment(Authentication authentication, @PathVariable UUID id) {
        log.info("Fetching payment with ID: {}", id);
        PaymentResponse response = paymentService.getTenantPayment(authentication.getName(), id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
