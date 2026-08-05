package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.PaymentCreateRequest;
import com.nstrange.saasmonolith.dto.PaymentResponse;
import com.nstrange.saasmonolith.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<PaymentResponse> createPayment(@RequestBody PaymentCreateRequest request) {
        log.info("Received payment creation request: {}", request);
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/successful")
    public ResponseEntity<PaymentResponse> successfulPayment(@RequestParam UUID paymentId) {
        log.info("Received successful payment request for paymentId: {}", paymentId);
        PaymentResponse response = paymentService.successfulPayment(paymentId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/failed")
    public ResponseEntity<PaymentResponse> failedPayment(@RequestParam UUID paymentId) {
        log.info("Received failed payment request for paymentId: {}", paymentId);
        PaymentResponse response = paymentService.failedPayment(paymentId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        log.info("Fetching all payments");
        List<PaymentResponse> payments = paymentService.getAllPayments();
        return ResponseEntity.status(HttpStatus.OK).body(payments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable UUID id) {
        log.info("Fetching payment with ID: {}", id);
        PaymentResponse response = paymentService.getPayment(id);
//        if (response == null) {
//            return ResponseEntity.notFound().build();
//        }
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}