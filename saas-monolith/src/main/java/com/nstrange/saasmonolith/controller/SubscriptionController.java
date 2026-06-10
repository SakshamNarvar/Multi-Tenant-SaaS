package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.SubscriptionCreateRequest;
import com.nstrange.saasmonolith.dto.SubscriptionResponse;
import com.nstrange.saasmonolith.dto.SubscriptionUpdateRequest;
import com.nstrange.saasmonolith.service.SubscriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/subscription/v1/create")
    public ResponseEntity<SubscriptionResponse> createSubscription(@RequestBody SubscriptionCreateRequest request) {
        log.info("Received request to create subscription");
        SubscriptionResponse response = subscriptionService.createSubscription(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/subscriptions/v1/")
    public ResponseEntity<List<SubscriptionResponse>> getAllSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions());
    }

    @GetMapping("/subscriptions/v1/{id}")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable UUID id) {
        SubscriptionResponse response = subscriptionService.getSubscription(id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/subscriptions/v1/{id}")
    public ResponseEntity<SubscriptionResponse> updateSubscription(@PathVariable UUID id, @RequestBody SubscriptionUpdateRequest request) {
        SubscriptionResponse response = subscriptionService.updateSubscription(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/subscriptions/v1/{id}")
    public ResponseEntity<Void> deleteSubscription(@PathVariable UUID id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }
}
