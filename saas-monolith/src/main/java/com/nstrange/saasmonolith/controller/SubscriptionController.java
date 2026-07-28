package com.nstrange.saasmonolith.controller;

//import com.nstrange.saasmonolith.dto.SubscriptionCreateRequest;
import com.nstrange.saasmonolith.dto.SubscriptionDetailsDto;
import com.nstrange.saasmonolith.dto.SubscriptionResponse;
//import com.nstrange.saasmonolith.dto.SubscriptionUpdateRequest;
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

    @PostMapping("/v1/subscribe")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<SubscriptionResponse> createSubscription(Authentication authentication, @RequestHeader("X-Plan-ID") UUID planId) {
        log.info("Received request to create subscription");
        SubscriptionResponse response = subscriptionService.createSubscription(authentication.getName(), planId);
        return ResponseEntity.ok(response);
    }

//    @PostMapping("/v1/create")
//    @PreAuthorize("hasRole('TENANT_ADMIN')")
//    public ResponseEntity<SubscriptionResponse> createSubscription(@RequestBody SubscriptionCreateRequest request) {
//        log.info("Received request to create subscription");
//        SubscriptionResponse response = subscriptionService.createSubscription(request);
//        return ResponseEntity.ok(response);
//   }

    @GetMapping("/v1/get-all")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<SubscriptionResponse>> getTenantSubscriptions(Authentication authentication) {
        return ResponseEntity.ok(subscriptionService.getTenantSubscriptions(authentication.getName()));
    }

    @GetMapping("/v1/{id}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<SubscriptionDetailsDto> getSubscriptionDetails(@PathVariable UUID id) {
        SubscriptionDetailsDto response = subscriptionService.getSubscriptionDetails(id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
}