package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.SubscriptionCreateRequest;
import com.nstrange.saasmonolith.dto.SubscriptionDetailsDto;
import com.nstrange.saasmonolith.dto.SubscriptionResponse;
import com.nstrange.saasmonolith.dto.SubscriptionUpdateRequest;
import com.nstrange.saasmonolith.service.SubscriptionService;
import lombok.extern.slf4j.Slf4j;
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

    @PostMapping("/v1/create")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<SubscriptionResponse> createSubscription(@RequestBody SubscriptionCreateRequest request) {
        log.info("Received request to create subscription");
        SubscriptionResponse response = subscriptionService.createSubscription(request);
        return ResponseEntity.ok(response);
    }

//    @GetMapping("/v1/")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<List<SubscriptionResponse>> getAllSubscriptions() {
//        return ResponseEntity.ok(subscriptionService.getAllSubscriptions());
//    }

//    @GetMapping("/v1/get-all")
//    @PreAuthorize("hasRole('TENANT_VIEWER')")
//    public ResponseEntity<List<SubscriptionResponse>> getTenantSubscriptions(@RequestHeader("X-Tenant-ID") UUID tenantId) {
//        return ResponseEntity.ok(subscriptionService.getTenantSubscriptions(tenantId));
//    }

    @GetMapping("/v1/get-all")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<SubscriptionResponse>> getTenantSubscriptions(Authentication authentication) {
        return ResponseEntity.ok(subscriptionService.getTenantSubscriptions(authentication.getName()));
    }

//    @GetMapping("/v1/get-platform")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<List<SubscriptionResponse>> getPlatformSubscriptions() {
//        return ResponseEntity.ok(subscriptionService.getPlatformSubscriptions());
//    }

    @GetMapping("/v1/{id}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<SubscriptionDetailsDto> getSubscriptionDetails(@PathVariable UUID id) {
        SubscriptionDetailsDto response = subscriptionService.getSubscriptionDetails(id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

//    @PatchMapping("/v1/{id}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<SubscriptionResponse> updateSubscription(@PathVariable UUID id, @RequestBody SubscriptionUpdateRequest request) {
//        SubscriptionResponse response = subscriptionService.updateSubscription(id, request);
//        return ResponseEntity.ok(response);
//    }
//
//    @DeleteMapping("/v1/{id}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<Void> deleteSubscription(@PathVariable UUID id) {
//        subscriptionService.deleteSubscription(id);
//        return ResponseEntity.noContent().build();
//    }
}