package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.PaymentCreateRequest;
import com.nstrange.saasmonolith.dto.PaymentResponse;
import com.nstrange.saasmonolith.dto.PaymentUpdateRequest;
import com.nstrange.saasmonolith.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@RequestBody PaymentCreateRequest request) {
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/successful")
    public ResponseEntity<PaymentResponse> successfulPayment(@RequestParam UUID paymentId) {
        PaymentResponse response = paymentService.successfulPayment(paymentId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/failed")
    public ResponseEntity<PaymentResponse> failedPayment(@RequestParam UUID paymentId) {
        PaymentResponse response = paymentService.failedPayment(paymentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable UUID id) {
        PaymentResponse response = paymentService.getPayment(id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    // This endpoint is for admin use only to update payment details (e.g. if we want to manually mark a payment as successful or failed)
//    @PatchMapping("/{id}")
//    public ResponseEntity<PaymentResponse> updatePayment(@PathVariable UUID id, @RequestBody PaymentUpdateRequest request) {
//        PaymentResponse response = paymentService.updatePayment(id, request);
//        return ResponseEntity.ok(response);
//    }

    // This endpoint is for admin use only to delete a payment record (e.g. if we want to delete a failed payment record that was created in error)
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deletePayment(@PathVariable UUID id) {
//        paymentService.deletePayment(id);
//        return ResponseEntity.noContent().build();
//    }
}

