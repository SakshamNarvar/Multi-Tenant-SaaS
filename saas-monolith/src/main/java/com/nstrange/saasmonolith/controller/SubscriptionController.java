package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.SubscriptionDetailsDto;
import com.nstrange.saasmonolith.dto.SubscriptionResponse;
import com.nstrange.saasmonolith.service.SubscriptionService;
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
@RequestMapping("/subscription")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/v1/subscribe-platform/{planId}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<SubscriptionResponse> subscribeToPlatformPlan(Authentication authentication, @PathVariable UUID planId) {
        log.info("Received request to create subscription for tenant.");
        SubscriptionResponse response = subscriptionService.initializeSubscriptionForTenant(authentication.getName(), planId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/v1/subscribe-end-customer/{customerId}")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<SubscriptionResponse> manuallyCreateSubscriptionForEndCustomer(Authentication authentication, @PathVariable UUID customerId, @RequestParam UUID planId) {
        log.info("Received request to create subscription for end customer.");
        SubscriptionResponse response = subscriptionService.initializeSubscriptionForEndCustomerManually(authentication.getName(), customerId, planId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/v1/get-all")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<SubscriptionResponse>> getTenantSubscriptions(Authentication authentication) {
        log.info("Received request to get all subscriptions for tenant: {}", authentication.getName());
        List<SubscriptionResponse> subscriptions = subscriptionService.getTenantSubscriptions(authentication.getName());
        return ResponseEntity.status(HttpStatus.OK).body(subscriptions);
    }

    @GetMapping("/v1/{id}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<SubscriptionDetailsDto> getSubscriptionDetails(Authentication authentication, @PathVariable UUID id) {
        log.info("Received request to get subscription details for ID: {}", id);
        SubscriptionDetailsDto response = subscriptionService.getSubscriptionDetails(authentication.getName(), id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/v1/{id}/cancel")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<SubscriptionResponse> cancelSubscription(@PathVariable UUID id) {
        log.info("Received request to cancel subscription with ID: {}", id);
        SubscriptionResponse response = subscriptionService.cancelSubscription(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
